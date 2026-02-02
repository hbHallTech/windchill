package ext.HT.ObsolescenceListener;

import org.apache.log4j.Logger;

import wt.doc.WTDocument;
import wt.epm.EPMDocument;
import wt.fc.Persistable;
import wt.fc.PersistenceHelper;
import wt.fc.QueryResult;
import wt.lifecycle.LifeCycleHelper;
import wt.lifecycle.LifeCycleManaged;
import wt.lifecycle.LifeCycleServerHelper;
import wt.lifecycle.LifeCycleServiceEvent;
import wt.lifecycle.State;
import wt.part.WTPart;
import wt.services.ServiceEventListenerAdapter;
import wt.session.SessionServerHelper;
import wt.util.WTException;
import wt.vc.Iterated;
import wt.vc.Mastered;
import wt.vc.VersionControlHelper;
import wt.vc.Versioned;
import wt.vc.wip.WorkInProgressHelper;

/**
 * Listener qui archive automatiquement la dernière itération de la révision N-1
 * lorsque la révision N passe à un état mature.
 *
 * Configuration via préférences organisation (HT/Obsolescence Listener):
 * - Activate: Oui/Non pour activer/désactiver le listener
 * - Mature States: Liste des états matures séparés par virgules (ex: PROTOTYPE,PRODUCTION)
 * - Archiving States: Liste des états d'archivage correspondants (ex: ARCHIVÉ,ANNULÉ)
 *
 * @author HT
 * @version 1.0
 */
public class ObsolescenceListener extends ServiceEventListenerAdapter {

    private static final Logger LOGGER = Logger.getLogger(ObsolescenceListener.class.getName());
    private static final String CLASSNAME = ObsolescenceListener.class.getName();

    /**
     * Point d'entrée du listener lors d'un événement de changement d'état de lifecycle.
     *
     * @param event L'événement de lifecycle
     */
    @Override
    public void notifyVetoableEvent(Object event) throws WTException {
        // Non utilisé - on utilise notifyEvent pour le post-processing
    }

    /**
     * Traitement post-changement d'état.
     * Appelé après que le changement d'état ait été effectué.
     *
     * @param event L'événement de lifecycle
     */
    @Override
    public void notifyEvent(Object event) {
        if (!(event instanceof LifeCycleServiceEvent)) {
            return;
        }

        LifeCycleServiceEvent lcEvent = (LifeCycleServiceEvent) event;

        // On ne traite que les événements STATE_CHANGE
        if (!LifeCycleServiceEvent.STATE_CHANGE.equals(lcEvent.getEventType())) {
            return;
        }

        try {
            processStateChange(lcEvent);
        } catch (Exception e) {
            LOGGER.error(CLASSNAME + " - Erreur lors du traitement de l'événement: " + e.getMessage(), e);
        }
    }

    /**
     * Traite le changement d'état d'un objet.
     *
     * @param event L'événement de changement d'état
     * @throws WTException En cas d'erreur Windchill
     */
    private void processStateChange(LifeCycleServiceEvent event) throws WTException {
        Persistable target = event.getEventTarget();

        // Vérifier si le listener est activé
        if (!ObsolescencePreferenceHelper.isListenerActivated()) {
            LOGGER.debug(CLASSNAME + " - Listener désactivé par préférence");
            return;
        }

        // Vérifier le type d'objet supporté
        if (!isSupportedType(target)) {
            return;
        }

        LifeCycleManaged lcmObject = (LifeCycleManaged) target;
        State newState = lcmObject.getState();

        LOGGER.debug(CLASSNAME + " - Changement d'état détecté: " + getObjectIdentity(target) + " -> " + newState.toString());

        // Vérifier si le nouvel état est un état mature
        String archivingState = ObsolescencePreferenceHelper.getArchivingStateForMatureState(newState.toString());

        if (archivingState == null) {
            LOGGER.debug(CLASSNAME + " - L'état " + newState.toString() + " n'est pas un état mature configuré");
            return;
        }

        LOGGER.info(CLASSNAME + " - État mature détecté: " + newState.toString() +
                   " -> État d'archivage correspondant: " + archivingState);

        // Récupérer et archiver la révision précédente
        archivePreviousRevision(target, archivingState);
    }

    /**
     * Vérifie si l'objet est d'un type supporté par le listener.
     *
     * @param obj L'objet à vérifier
     * @return true si le type est supporté
     */
    private boolean isSupportedType(Persistable obj) {
        return obj instanceof WTPart || obj instanceof WTDocument || obj instanceof EPMDocument;
    }

    /**
     * Archive la dernière itération de la révision précédente.
     *
     * @param currentObject L'objet courant (révision N)
     * @param archivingState L'état d'archivage à appliquer
     * @throws WTException En cas d'erreur Windchill
     */
    private void archivePreviousRevision(Persistable currentObject, String archivingState) throws WTException {
        if (!(currentObject instanceof Versioned)) {
            LOGGER.warn(CLASSNAME + " - L'objet n'est pas versionné: " + getObjectIdentity(currentObject));
            return;
        }

        Versioned currentVersioned = (Versioned) currentObject;

        // Récupérer le master
        Mastered master = (Mastered) currentVersioned.getMaster();

        // Récupérer toutes les révisions
        QueryResult allVersions = VersionControlHelper.service.allVersionsOf(master);

        if (allVersions == null || allVersions.size() == 0) {
            LOGGER.debug(CLASSNAME + " - Aucune version trouvée pour le master");
            return;
        }

        // Trouver la révision précédente (N-1)
        Versioned previousRevision = findPreviousRevision(currentVersioned, allVersions);

        if (previousRevision == null) {
            LOGGER.info(CLASSNAME + " - Pas de révision précédente trouvée pour: " + getObjectIdentity(currentObject));
            return;
        }

        // Récupérer la dernière itération de la révision précédente
        Iterated latestIterationOfPreviousRevision = getLatestIteration(previousRevision);

        if (latestIterationOfPreviousRevision == null) {
            LOGGER.warn(CLASSNAME + " - Impossible de récupérer la dernière itération de la révision précédente");
            return;
        }

        // Vérifier les conditions avant d'archiver
        if (!canChangeState(latestIterationOfPreviousRevision)) {
            LOGGER.warn(CLASSNAME + " - Impossible de changer l'état de: " +
                       getObjectIdentity((Persistable) latestIterationOfPreviousRevision));
            return;
        }

        // Changer l'état
        changeStateToArchived(latestIterationOfPreviousRevision, archivingState);
    }

    /**
     * Trouve la révision immédiatement précédente (N-1).
     *
     * @param currentVersioned La révision courante
     * @param allVersions Toutes les versions du master
     * @return La révision précédente ou null si non trouvée
     * @throws WTException En cas d'erreur
     */
    private Versioned findPreviousRevision(Versioned currentVersioned, QueryResult allVersions) throws WTException {
        String currentVersionId = currentVersioned.getVersionIdentifier().getValue();
        Versioned previousRevision = null;
        String previousVersionId = null;

        LOGGER.debug(CLASSNAME + " - Recherche de la révision précédente pour version: " + currentVersionId);

        // Parcourir toutes les versions pour trouver celle immédiatement avant la courante
        while (allVersions.hasMoreElements()) {
            Versioned version = (Versioned) allVersions.nextElement();
            String versionId = version.getVersionIdentifier().getValue();

            // On ne compare que les identifiants de révision (version), pas les itérations
            // On cherche une révision différente de la courante
            if (!versionId.equals(currentVersionId)) {
                // Comparer pour trouver la révision immédiatement inférieure
                if (previousVersionId == null || isVersionGreater(versionId, previousVersionId)) {
                    // Vérifier que cette version est bien inférieure à la courante
                    if (isVersionLessThan(versionId, currentVersionId)) {
                        previousVersionId = versionId;
                        previousRevision = version;
                    }
                }
            }
        }

        if (previousRevision != null) {
            LOGGER.debug(CLASSNAME + " - Révision précédente trouvée: " + previousVersionId);
        }

        return previousRevision;
    }

    /**
     * Compare deux identifiants de version.
     * Supporte les formats: A, B, C... ou 0, 1, 2...
     *
     * @param version1 Premier identifiant
     * @param version2 Second identifiant
     * @return true si version1 > version2
     */
    private boolean isVersionGreater(String version1, String version2) {
        try {
            // Essayer de comparer comme des nombres
            int v1 = Integer.parseInt(version1);
            int v2 = Integer.parseInt(version2);
            return v1 > v2;
        } catch (NumberFormatException e) {
            // Comparer comme des chaînes (A, B, C...)
            return version1.compareTo(version2) > 0;
        }
    }

    /**
     * Compare deux identifiants de version.
     *
     * @param version1 Premier identifiant
     * @param version2 Second identifiant
     * @return true si version1 < version2
     */
    private boolean isVersionLessThan(String version1, String version2) {
        try {
            int v1 = Integer.parseInt(version1);
            int v2 = Integer.parseInt(version2);
            return v1 < v2;
        } catch (NumberFormatException e) {
            return version1.compareTo(version2) < 0;
        }
    }

    /**
     * Récupère la dernière itération d'une révision.
     *
     * @param versioned La révision
     * @return La dernière itération
     * @throws WTException En cas d'erreur
     */
    private Iterated getLatestIteration(Versioned versioned) throws WTException {
        if (!(versioned instanceof Iterated)) {
            return null;
        }

        QueryResult iterations = VersionControlHelper.service.allIterationsOf((Iterated) versioned);

        Iterated latestIteration = null;
        long latestIterationNumber = -1;

        while (iterations.hasMoreElements()) {
            Iterated iteration = (Iterated) iterations.nextElement();
            long iterNum = Long.parseLong(iteration.getIterationIdentifier().getValue());

            if (iterNum > latestIterationNumber) {
                latestIterationNumber = iterNum;
                latestIteration = iteration;
            }
        }

        return latestIteration;
    }

    /**
     * Vérifie si l'objet peut changer d'état.
     *
     * @param iterated L'objet à vérifier
     * @return true si le changement d'état est possible
     */
    private boolean canChangeState(Iterated iterated) {
        try {
            // Vérifier si l'objet est checked-out
            if (WorkInProgressHelper.isCheckedOut((wt.vc.wip.Workable) iterated)) {
                LOGGER.warn(CLASSNAME + " - L'objet est checked-out: " + getObjectIdentity((Persistable) iterated));
                return false;
            }
        } catch (WTException e) {
            LOGGER.warn(CLASSNAME + " - Erreur lors de la vérification du check-out: " + e.getMessage());
            return false;
        } catch (ClassCastException e) {
            // L'objet n'est pas Workable, on continue
        }

        // Vérifier si l'objet est dans un workflow (simplifié - vérification de base)
        try {
            if (iterated instanceof LifeCycleManaged) {
                LifeCycleManaged lcm = (LifeCycleManaged) iterated;
                // On pourrait ajouter d'autres vérifications ici si nécessaire
            }
        } catch (Exception e) {
            LOGGER.warn(CLASSNAME + " - Erreur lors de la vérification du workflow: " + e.getMessage());
            return false;
        }

        return true;
    }

    /**
     * Change l'état de l'objet vers l'état d'archivage.
     *
     * @param iterated L'objet à archiver
     * @param archivingState L'état d'archivage cible
     * @throws WTException En cas d'erreur
     */
    private void changeStateToArchived(Iterated iterated, String archivingState) throws WTException {
        if (!(iterated instanceof LifeCycleManaged)) {
            LOGGER.warn(CLASSNAME + " - L'objet n'est pas géré par lifecycle: " + getObjectIdentity((Persistable) iterated));
            return;
        }

        LifeCycleManaged lcmObject = (LifeCycleManaged) iterated;
        State currentState = lcmObject.getState();

        // Vérifier si l'objet est déjà dans l'état cible
        if (currentState.toString().equals(archivingState)) {
            LOGGER.info(CLASSNAME + " - L'objet est déjà dans l'état d'archivage: " + getObjectIdentity((Persistable) iterated));
            return;
        }

        LOGGER.info(CLASSNAME + " - Changement d'état de " + getObjectIdentity((Persistable) iterated) +
                   " de " + currentState.toString() + " vers " + archivingState);

        // Exécuter le changement d'état avec les privilèges système
        boolean accessEnforced = SessionServerHelper.manager.setAccessEnforced(false);
        try {
            State targetState = State.toState(archivingState);

            // Vérifier si la transition est valide
            if (!isValidTransition(lcmObject, targetState)) {
                LOGGER.warn(CLASSNAME + " - Transition non valide de " + currentState.toString() +
                           " vers " + archivingState + " pour " + getObjectIdentity((Persistable) iterated));
                return;
            }

            // Effectuer le changement d'état
            LifeCycleHelper.service.setLifeCycleState(lcmObject, targetState);

            LOGGER.info(CLASSNAME + " - État changé avec succès pour: " + getObjectIdentity((Persistable) iterated));

        } catch (Exception e) {
            LOGGER.error(CLASSNAME + " - Erreur lors du changement d'état: " + e.getMessage(), e);
        } finally {
            SessionServerHelper.manager.setAccessEnforced(accessEnforced);
        }
    }

    /**
     * Vérifie si la transition vers l'état cible est valide.
     *
     * @param lcmObject L'objet lifecycle managed
     * @param targetState L'état cible
     * @return true si la transition est valide
     */
    private boolean isValidTransition(LifeCycleManaged lcmObject, State targetState) {
        try {
            // Récupérer les transitions valides depuis l'état courant
            State[] validStates = LifeCycleServerHelper.service.getValidTransitions(lcmObject);

            if (validStates != null) {
                for (State state : validStates) {
                    if (state.equals(targetState)) {
                        return true;
                    }
                }
            }

            LOGGER.debug(CLASSNAME + " - Transitions valides depuis " + lcmObject.getState().toString() + ":");
            if (validStates != null) {
                for (State state : validStates) {
                    LOGGER.debug(CLASSNAME + "   - " + state.toString());
                }
            }

        } catch (WTException e) {
            LOGGER.warn(CLASSNAME + " - Erreur lors de la vérification des transitions: " + e.getMessage());
        }

        return false;
    }

    /**
     * Retourne une représentation lisible de l'objet.
     *
     * @param obj L'objet
     * @return Une chaîne d'identification
     */
    private String getObjectIdentity(Persistable obj) {
        try {
            if (obj instanceof WTPart) {
                WTPart part = (WTPart) obj;
                return "WTPart[" + part.getNumber() + " " + part.getName() + " " +
                       part.getVersionIdentifier().getValue() + "." +
                       ((Iterated) part).getIterationIdentifier().getValue() + "]";
            } else if (obj instanceof WTDocument) {
                WTDocument doc = (WTDocument) obj;
                return "WTDocument[" + doc.getNumber() + " " + doc.getName() + " " +
                       doc.getVersionIdentifier().getValue() + "." +
                       ((Iterated) doc).getIterationIdentifier().getValue() + "]";
            } else if (obj instanceof EPMDocument) {
                EPMDocument epm = (EPMDocument) obj;
                return "EPMDocument[" + epm.getNumber() + " " + epm.getName() + " " +
                       epm.getVersionIdentifier().getValue() + "." +
                       ((Iterated) epm).getIterationIdentifier().getValue() + "]";
            }
        } catch (Exception e) {
            // Ignorer les erreurs de formatage
        }
        return obj.toString();
    }
}
