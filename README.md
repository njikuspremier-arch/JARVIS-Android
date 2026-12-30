# JARVIS Android — version 4.1 (code 18)

Assistant Android en français, prototype évolutif inspiré de JARVIS.

## Correctif 3.6\n\nLa recherche dans les fiches hors ligne et les réponses scientifiques vérifie maintenant les termes avec accents et sans accents. Cela corrige un décalage entre la normalisation française (qui retirait les accents) et plusieurs mots-clés de la base de connaissances.\n\n## État actuel vérifié dans le code

- **Reconnaissance vocale : Whisper Tiny multilingue configuré en français**, via la bibliothèque Android Whisper. Le modèle est téléchargé séparément depuis le bouton de l'application.
- **Moonshine Tiny FR : NON intégré à cette version.** Le modèle français existe en 27 M paramètres, mais le dépôt ONNX communautaire contient des fichiers encoder/decoder ONNX et tokenizer. Le runtime mobile Moonshine officiel accepte ses propres fichiers ORT; une conversion, un pipeline de décodage compatible et des tests Android sont nécessaires avant de le substituer. Il ne faut pas annoncer Moonshine comme fonctionnel avant cela.
- **Hey Jarvis :** service d'écoute de premier plan basé sur Whisper. Il transcrit des fenêtres audio de 5 secondes et recherche la phrase de réveil; cette approche peut couper des phrases et manquer le mot-clé. Android peut interrompre le micro/service selon les permissions et les optimisations batterie.
- **Dialogue :** règles françaises, base de fiches hors ligne, mémoire locale SQLite et routage vers une IA cloud si une clé et Internet sont configurés. Ce n'est pas un grand modèle IA embarqué.
- **Recherche web :** les requêtes explicites sont traitées dans l'application via Gemini avec Google Search grounding activé pour obtenir des informations web; cela exige une clé API valide, une connexion et la disponibilité de la fonction de grounding. La réponse reste dans le chat Jarvis.
- **Calculs :** calcul exact BigInteger pour expressions entières, parenthèses et puissances (exposants jusqu’à 10 000) ; double précision pour fonctions et fractions.
- **Apprentissage :** stocke les faits et réponses saisis dans SQLite; cela n'entraîne pas les paramètres d'un LLM. Les faits sont séparés des messages d'historique.
- **Contacts et appels :** recherche des contacts et ouvre le composeur Android; certaines actions nécessitent encore une confirmation ou un écran Android. L'appel silencieux automatique n'est pas promis.
- **Applications :** lancement par noms/intentions pour les apps détectables par Android; pas de contrôle universel de toutes les applications.
- **Voix de sortie :** synthèse TTS Android, langue française et réglages pitch/vitesse. Le bouton de voix masculine conduit aux paramètres/installation d'un moteur TTS externe; aucune voix JARVIS de film n'est intégrée.
- **Interface :** tableau de bord bleu nuit/cyan, historiques masqués au démarrage, titres conservés lors du vidage des messages.

## Version et build

- Version : **3.6**
- VersionCode : **13**
- Android minimum : API 26
- Cible : API 28, compilation SDK 35
- Java/Kotlin : 17
- APK de workflow : build debug, pas une release signée Play Store.

## Capacités prévues mais non garanties

La compilation ne valide pas les tests réels du microphone, du service en arrière-plan, de la transcription sur l'accent de l'utilisateur, des appels, des permissions ou de la stabilité sur chaque appareil. Une comparaison complète avec Bella est impossible sans une liste de fonctionnalités et un test comparatif de référence.

## Architecture et limites

Le projet combine des règles locales, des fiches hors ligne, des actions Android, SQLite et un accès IA cloud configuré par l'utilisateur. Il n'embarque pas de modèle conversationnel généraliste local. Sur un téléphone avec 2 Go de RAM physique, un LLM local plus gros peut provoquer des ralentissements ou des arrêts mémoire.


## Audit de stabilité — 30 décembre 2026

- Deux workflows GitHub déclenchaient chacun une compilation debug sur chaque push; le workflow redondant `build-apk.yml` a été retiré pour éviter les builds doubles/confus. `android-build.yml` reste le workflow unique.
- La version déclarée est maintenant 4.1 / code 18.
- Limites non corrigées par ce changement : aucun test instrumenté sur l'Infinix cible; Hey Jarvis permanent reste désactivé; le mode Gemini direct utilise encore une clé API; l'intégration Moonshine est déclarée en dépendance mais son pipeline français n'est pas activé dans l'app; la voix masculine dédiée n'est pas embarquée.
- Compilation réussie ne vaut pas test fonctionnel réel. Vérifier sur appareil : lancement, permissions micro, dictée Android, transcription Whisper, lancement d'apps, contacts/appel, rappels, rotations, téléchargement et usage mémoire.
