================================================================================
                    LISTENER D'OBSOLESCENCE AUTOMATIQUE HT
                              Version 1.0
================================================================================

DESCRIPTION
-----------
Ce listener Windchill archive automatiquement la dernière itération de la
révision N-1 lorsque la révision courante (N) passe à un état mature configuré.

Exemple:
- Article 123 révision 1.1 passe à PROTOTYPE
- => La révision 0.2 (dernière itération de la révision 0) passe à ARCHIVÉ

Types d'objets supportés:
- WTPart (Articles)
- WTDocument (Documents)
- EPMDocument (Documents CAO)


PRÉREQUIS
---------
- Windchill 13.0.2 ou supérieur
- Java 11+
- Droits administrateur pour l'installation


FICHIERS FOURNIS
----------------
ext/HT/ObsolescenceListener/
├── ObsolescenceListener.java          # Classe principale du listener
├── ObsolescencePreferenceHelper.java  # Utilitaire de gestion des préférences
├── service.properties.xconf           # Configuration d'enregistrement du listener
├── preferences-definition.xml         # Définition des préférences Windchill
└── README.txt                         # Ce fichier


INSTALLATION
------------

1. Compiler et déployer les classes Java:

   a. Compiler le projet:
      mvn clean package

   b. Copier le JAR dans Windchill:
      Copier target/*.jar vers ${WT_HOME}/codebase/WEB-INF/lib/

2. Déployer le fichier de configuration xconf:

   a. Copier le fichier service.properties.xconf:
      Copier vers ${WT_HOME}/codebase/ext/HT/ObsolescenceListener/

   b. Propager la configuration:
      cd ${WT_HOME}/bin
      xconfmanager -p

3. Charger les définitions de préférences:

   a. Copier preferences-definition.xml:
      Copier vers ${WT_HOME}/codebase/ext/HT/ObsolescenceListener/

   b. Charger les préférences:
      cd ${WT_HOME}/bin
      windchill wt.load.LoadFromFile -d ext/HT/ObsolescenceListener -f preferences-definition.xml

4. Redémarrer Windchill:

   cd ${WT_HOME}/bin
   windchill stop
   windchill start


CONFIGURATION DES PRÉFÉRENCES
-----------------------------
Les préférences sont accessibles via:
Site > Utilitaires > Gestionnaire de préférences > HT > Obsolescence Listener

Au niveau ORGANISATION, configurer:

1. Activate (Activer le listener)
   - Valeur: true ou false
   - Description: Active ou désactive le listener

2. Mature States (États matures)
   - Valeur: Liste séparée par virgules
   - Exemple: PROTOTYPE,PRODUCTION
   - Description: États qui déclenchent l'archivage de N-1

3. Archiving States (États d'archivage)
   - Valeur: Liste séparée par virgules
   - Exemple: ARCHIVÉ,ANNULÉ
   - Description: États cibles pour la révision N-1

IMPORTANT: L'ordre des états doit correspondre entre les deux listes.
           Le 1er état mature utilise le 1er état d'archivage, etc.


EXEMPLE DE CONFIGURATION
------------------------
Scénario:
- Quand un objet passe à PROTOTYPE, archiver N-1 avec l'état ARCHIVÉ
- Quand un objet passe à PRODUCTION, archiver N-1 avec l'état ANNULÉ

Configuration:
- Activate = true
- Mature States = PROTOTYPE,PRODUCTION
- Archiving States = ARCHIVÉ,ANNULÉ


COMPORTEMENT DU LISTENER
------------------------
Le listener:
1. S'active uniquement si la préférence "Activate" est à true
2. Vérifie si le nouvel état est dans la liste "Mature States"
3. Récupère la dernière itération de la révision N-1
4. Vérifie que l'objet N-1 n'est pas checked-out
5. Vérifie que la transition vers l'état d'archivage est valide
6. Applique le changement d'état

Cas où le listener ne fait rien:
- Révision 0 (pas de révision antérieure)
- N-1 déjà dans l'état cible
- N-1 checked-out
- Transition non valide dans le lifecycle
- Préférence Activate = false


LOGS
----
Les logs sont écrits dans le MethodServer avec le logger:
ext.HT.ObsolescenceListener.ObsolescenceListener

Niveaux:
- DEBUG: Informations détaillées de traitement
- INFO: Changements d'état effectués
- WARN: Situations non bloquantes (checkout, transition invalide)
- ERROR: Erreurs lors du traitement

Pour activer les logs DEBUG, ajouter dans log4jMethodServer.properties:
log4j.logger.ext.HT.ObsolescenceListener=DEBUG


DÉPANNAGE
---------

Problème: Le listener ne se déclenche pas
- Vérifier que la préférence Activate = true
- Vérifier les logs pour les messages DEBUG
- Vérifier que le service.properties.xconf est propagé (xconfmanager -p)
- Redémarrer le MethodServer

Problème: L'état de N-1 ne change pas
- Vérifier que la transition est valide dans le lifecycle
- Vérifier que N-1 n'est pas checked-out
- Vérifier les logs WARN pour le message d'erreur

Problème: Erreur de préférences
- Vérifier que les préférences sont définies au niveau Organisation
- Vérifier que le nombre d'états matures = nombre d'états d'archivage


SUPPORT
-------
Contact: Équipe HT
Version: 1.0
Date: 2024

================================================================================
