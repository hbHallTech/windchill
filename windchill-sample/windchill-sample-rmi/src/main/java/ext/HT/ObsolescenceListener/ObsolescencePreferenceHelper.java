package ext.HT.ObsolescenceListener;

import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;

import wt.org.WTOrganization;
import wt.prefs.Preferences;
import wt.prefs.PreferencesHelper;
import wt.session.SessionHelper;
import wt.util.WTException;

/**
 * Classe utilitaire pour la gestion des préférences du listener d'obsolescence.
 *
 * Préférences attendues au niveau organisation dans le répertoire:
 * /HT/Obsolescence Listener/
 *
 * Préférences:
 * - Activate: "true" ou "false" (Oui/Non)
 * - Mature States: Liste d'états séparés par virgules (ex: "PROTOTYPE,PRODUCTION")
 * - Archiving States: Liste d'états correspondants (ex: "ARCHIVÉ,ANNULÉ")
 *
 * @author HT
 * @version 1.0
 */
public class ObsolescencePreferenceHelper {

    private static final Logger LOGGER = Logger.getLogger(ObsolescencePreferenceHelper.class.getName());
    private static final String CLASSNAME = ObsolescencePreferenceHelper.class.getName();

    // Chemins des préférences
    public static final String PREFERENCE_NODE = "/HT/Obsolescence Listener";
    public static final String PREF_ACTIVATE = "Activate";
    public static final String PREF_MATURE_STATES = "Mature States";
    public static final String PREF_ARCHIVING_STATES = "Archiving States";

    // Valeurs par défaut
    private static final String DEFAULT_ACTIVATE = "false";
    private static final String DEFAULT_MATURE_STATES = "";
    private static final String DEFAULT_ARCHIVING_STATES = "";

    // Cache pour les préférences (évite les lectures répétées)
    private static Map<String, String> matureToArchiveStateMap = null;
    private static Long cacheTimestamp = null;
    private static final long CACHE_DURATION_MS = 60000; // 1 minute

    /**
     * Vérifie si le listener est activé.
     *
     * @return true si le listener est activé
     */
    public static boolean isListenerActivated() {
        try {
            String activateValue = getPreferenceValue(PREF_ACTIVATE, DEFAULT_ACTIVATE);
            boolean activated = "true".equalsIgnoreCase(activateValue) ||
                               "oui".equalsIgnoreCase(activateValue) ||
                               "yes".equalsIgnoreCase(activateValue) ||
                               "1".equals(activateValue);

            LOGGER.debug(CLASSNAME + " - Préférence Activate: " + activateValue + " -> " + activated);
            return activated;

        } catch (Exception e) {
            LOGGER.error(CLASSNAME + " - Erreur lors de la lecture de la préférence Activate: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Retourne l'état d'archivage correspondant à un état mature.
     *
     * @param matureState L'état mature
     * @return L'état d'archivage correspondant, ou null si non trouvé
     */
    public static String getArchivingStateForMatureState(String matureState) {
        try {
            Map<String, String> stateMap = getMatureToArchiveStateMap();

            if (stateMap == null || stateMap.isEmpty()) {
                LOGGER.debug(CLASSNAME + " - Aucune correspondance état mature/archivage configurée");
                return null;
            }

            // Recherche insensible à la casse
            for (Map.Entry<String, String> entry : stateMap.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(matureState)) {
                    return entry.getValue();
                }
            }

            return null;

        } catch (Exception e) {
            LOGGER.error(CLASSNAME + " - Erreur lors de la récupération de l'état d'archivage: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Retourne la map des correspondances état mature -> état d'archivage.
     * Utilise un cache pour optimiser les performances.
     *
     * @return Map des correspondances
     */
    private static synchronized Map<String, String> getMatureToArchiveStateMap() {
        // Vérifier si le cache est encore valide
        if (matureToArchiveStateMap != null && cacheTimestamp != null) {
            long now = System.currentTimeMillis();
            if (now - cacheTimestamp < CACHE_DURATION_MS) {
                return matureToArchiveStateMap;
            }
        }

        // Recharger les préférences
        try {
            matureToArchiveStateMap = buildStateMap();
            cacheTimestamp = System.currentTimeMillis();
        } catch (Exception e) {
            LOGGER.error(CLASSNAME + " - Erreur lors du chargement de la map d'états: " + e.getMessage(), e);
            matureToArchiveStateMap = new HashMap<>();
        }

        return matureToArchiveStateMap;
    }

    /**
     * Construit la map des correspondances à partir des préférences.
     *
     * @return Map des correspondances état mature -> état d'archivage
     * @throws WTException En cas d'erreur
     */
    private static Map<String, String> buildStateMap() throws WTException {
        Map<String, String> stateMap = new HashMap<>();

        String matureStatesStr = getPreferenceValue(PREF_MATURE_STATES, DEFAULT_MATURE_STATES);
        String archivingStatesStr = getPreferenceValue(PREF_ARCHIVING_STATES, DEFAULT_ARCHIVING_STATES);

        LOGGER.debug(CLASSNAME + " - Mature States préférence: " + matureStatesStr);
        LOGGER.debug(CLASSNAME + " - Archiving States préférence: " + archivingStatesStr);

        if (matureStatesStr == null || matureStatesStr.trim().isEmpty()) {
            return stateMap;
        }

        if (archivingStatesStr == null || archivingStatesStr.trim().isEmpty()) {
            LOGGER.warn(CLASSNAME + " - Mature States configuré mais pas d'Archiving States correspondants");
            return stateMap;
        }

        // Parser les listes
        String[] matureStates = matureStatesStr.split(",");
        String[] archivingStates = archivingStatesStr.split(",");

        if (matureStates.length != archivingStates.length) {
            LOGGER.error(CLASSNAME + " - Le nombre d'états matures (" + matureStates.length +
                        ") ne correspond pas au nombre d'états d'archivage (" + archivingStates.length + ")");
            return stateMap;
        }

        // Construire la map
        for (int i = 0; i < matureStates.length; i++) {
            String matureState = matureStates[i].trim();
            String archivingState = archivingStates[i].trim();

            if (!matureState.isEmpty() && !archivingState.isEmpty()) {
                stateMap.put(matureState, archivingState);
                LOGGER.debug(CLASSNAME + " - Correspondance ajoutée: " + matureState + " -> " + archivingState);
            }
        }

        return stateMap;
    }

    /**
     * Récupère la valeur d'une préférence au niveau organisation.
     *
     * @param preferenceKey La clé de la préférence
     * @param defaultValue La valeur par défaut si non trouvée
     * @return La valeur de la préférence
     * @throws WTException En cas d'erreur
     */
    private static String getPreferenceValue(String preferenceKey, String defaultValue) throws WTException {
        try {
            // Récupérer l'organisation de l'utilisateur courant
            WTOrganization org = getCurrentUserOrganization();

            if (org == null) {
                LOGGER.warn(CLASSNAME + " - Impossible de déterminer l'organisation de l'utilisateur courant");
                return defaultValue;
            }

            // Récupérer les préférences au niveau organisation
            Preferences prefs = PreferencesHelper.service.getPreferences(PREFERENCE_NODE, org);

            if (prefs == null) {
                LOGGER.debug(CLASSNAME + " - Noeud de préférences non trouvé: " + PREFERENCE_NODE);
                return defaultValue;
            }

            String value = prefs.get(preferenceKey, defaultValue);
            LOGGER.debug(CLASSNAME + " - Préférence " + preferenceKey + " = " + value);

            return value;

        } catch (Exception e) {
            LOGGER.warn(CLASSNAME + " - Erreur lors de la lecture de la préférence " + preferenceKey +
                       ": " + e.getMessage());
            return defaultValue;
        }
    }

    /**
     * Récupère l'organisation de l'utilisateur courant.
     *
     * @return L'organisation ou null
     */
    private static WTOrganization getCurrentUserOrganization() {
        try {
            wt.org.WTPrincipal principal = SessionHelper.manager.getPrincipal();

            if (principal instanceof wt.org.WTUser) {
                wt.org.WTUser user = (wt.org.WTUser) principal;
                return user.getOrganization();
            }

            return null;

        } catch (Exception e) {
            LOGGER.warn(CLASSNAME + " - Erreur lors de la récupération de l'organisation: " + e.getMessage());
            return null;
        }
    }

    /**
     * Invalide le cache des préférences.
     * Utile après une modification des préférences.
     */
    public static synchronized void invalidateCache() {
        matureToArchiveStateMap = null;
        cacheTimestamp = null;
        LOGGER.debug(CLASSNAME + " - Cache des préférences invalidé");
    }

    /**
     * Retourne les états matures configurés.
     *
     * @return Tableau des états matures
     */
    public static String[] getMatureStates() {
        try {
            String matureStatesStr = getPreferenceValue(PREF_MATURE_STATES, DEFAULT_MATURE_STATES);

            if (matureStatesStr == null || matureStatesStr.trim().isEmpty()) {
                return new String[0];
            }

            String[] states = matureStatesStr.split(",");
            for (int i = 0; i < states.length; i++) {
                states[i] = states[i].trim();
            }

            return states;

        } catch (Exception e) {
            LOGGER.error(CLASSNAME + " - Erreur lors de la récupération des états matures: " + e.getMessage());
            return new String[0];
        }
    }

    /**
     * Retourne les états d'archivage configurés.
     *
     * @return Tableau des états d'archivage
     */
    public static String[] getArchivingStates() {
        try {
            String archivingStatesStr = getPreferenceValue(PREF_ARCHIVING_STATES, DEFAULT_ARCHIVING_STATES);

            if (archivingStatesStr == null || archivingStatesStr.trim().isEmpty()) {
                return new String[0];
            }

            String[] states = archivingStatesStr.split(",");
            for (int i = 0; i < states.length; i++) {
                states[i] = states[i].trim();
            }

            return states;

        } catch (Exception e) {
            LOGGER.error(CLASSNAME + " - Erreur lors de la récupération des états d'archivage: " + e.getMessage());
            return new String[0];
        }
    }
}
