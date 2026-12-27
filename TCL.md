# Lounge TCL 1.2.1-tcl.2

Portage de 1.0.2-tcl.2 sur Gingerbreadfork/lounge v1.2.1 (b202059ad082df8ee32e8010f6d7e5b19893ff37). Version compilée et installée sur TCL AFTDEC012E sous Fire OS 8. Paquet tv.lounge.launcher.tcl, version Android 40, armeabi-v7a.

## Changements

- Si la connexion ADB interne est indisponible sur AFTDEC012E, « Redémarrer cette TV » ouvre « Appareil et logiciel ». Choisir « Redémarrer » dans Fire OS et confirmer.
- Le service Android facultatif dans tools/RetourTCL utilise les événements d’accessibilité de changement de fenêtre pour reconnaître l’accueil Amazon. Il laisse à Home on Fire la gestion de la touche Accueil. Il privilégie le paquet TCL puis cherche Lounge officiel. Il nécessite une installation et une activation distinctes.

- Wholphin utilise la prise en charge native du plugin Jellyfin 1.2.1. Le nom Wholphin TCL et l’identifiant local.tcl.wholphin restent en place pour les anciennes rangées et la galerie. Activer la connexion automatique dans Wholphin avec un profil sans NIP pour les liens directs.
- L’économiseur interne démarre après deux minutes dans Lounge. Il garde la galerie de fonds Jellyfin, le filtre de dimensions de 1.0.2-tcl.2, le délai de 30 secondes et la première touche de réveil. Le rendu et le préchargement proviennent de 1.2.1. Le maintien de l’écran cesse après 28 minutes supplémentaires. Fire OS décide de la veille physique.
- Graphite, préférences TCL, raccourcis et réglages Amazon sont repris. Les sources des deux raccourcis externes se trouvent dans tools/TCL-shortcuts.
- Retour à l’accueil au réveil expérimental. Uniquement pour le paquet TCL de production sur AFTDEC012E, avec Home on Fire actif ou le service Home de Lounge déjà configuré. La vérification repose sur les événements récents d’utilisation Android, sans les enregistrer. Elle exige l’accès aux statistiques d’utilisation déjà accordé. Le code ne change aucune permission. Il faut deux observations consécutives de l’accueil Amazon. La fenêtre est limitée à huit secondes et à deux tentatives. Sans événement récent, quand le processus est arrêté au réveil ou si Fire OS bloque le lancement en arrière-plan, le retour peut échouer. Le démarrage complet avec Home on Fire utilise BOOT_COMPLETED. Le service natif garde son propre démarrage.

## Construction sous Windows

Extraire dans un chemin court. Installer JDK 17 ou 21, SDK Android 37 et Build Tools 37, NDK 27.2.12479018, outils C++ MSVC, CMake, Python 3, Git Bash, Node et pnpm 10, Rust stable et cargo-ndk 4.1.2. Préparer les cibles avec rustup target add armv7-linux-androideabi wasm32-unknown-unknown. Les dépendances doivent être disponibles. Le script reconstruit le compagnon, les plugins, le moteur natif et les liaisons Kotlin.

Dans PowerShell, exécuter .\Build-TCL.ps1 pour un paquet debug parallèle. Le correctif automatique de réveil est inactif dans ce paquet afin de ne pas concurrencer l’installation principale.

Pour la mise à jour, travailler sur le PC qui possède les clés d’origine. Configurer localement lounge.storeFile, lounge.storePassword, lounge.keyAlias et lounge.keyPassword dans le gradle.properties de l’utilisateur. Définir LOUNGE_PUBLISHER_KEY vers la clé originale du plugin. Lancer .\Build-TCL.ps1 -Release. Ne pas partager les fichiers de signature.

## Vérification ADB

.\Deploy-TCL.ps1 -Tv IP:5555 vérifie la cible. La variable LOUNGE_TV peut aussi fournir son adresse. Vérifier le modèle, la version, GET_USAGE_STATS, le service actif et le véritable composant HOME. Utiliser .\Deploy-TCL.ps1 -Tv IP:5555 -Install pour mettre à jour avec adb install -r et ouvrir Lounge. Ajouter -Debug pour l’application parallèle. Le script ne désinstalle rien et ne change aucun service.

Vérifier les réglages réseau, Bluetooth, applications et appareil, la galerie et l’ouverture d’un épisode. Tester plusieurs réveils depuis l’accueil, depuis un film et depuis HDMI. Vérifier aussi le démarrage complet. Si la signature est refusée, conserver l’installation et retrouver la clé initiale. Ne pas activer deux gestionnaires du bouton Home à la fois.

## État

Tests Kotlin isolés dans tools/TclTest.kt et simulation historique tools/TimerTest.kt. Vérification syntaxique Rust, XML et PowerShell. Compilation de production et installation par mise à jour vérifiées. Les 43 tests du plugin et les tests Kotlin TCL passent.
