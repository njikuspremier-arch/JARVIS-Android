# JARVIS Android — version 2 prototype

Assistant vocal Android en français, inspiré du style JARVIS. Les fonctions ci-dessous sont des modules expérimentaux du code; elles doivent être validées sur appareil.

## Les dix axes convenus
1. **Mot-clé Hey Jarvis** : détection Vosk dans un service de premier plan, démarré manuellement.
2. **Reconnaissance vocale hors ligne** : modèle français Vosk téléchargé dans l'application. Le téléchargement du modèle est distinct de l'APK.
3. **Écoute écran éteint / arrière-plan** : service Android avec notification permanente; Android et les fabricants peuvent arrêter le micro/service, l'app doit rester autorisée. La notification possède maintenant un bouton d’arrêt.
4. **Compréhension contextuelle** : normalisation de texte, synonymes simples et suivi de quelques demandes de relance (pourquoi, détaille, exemple, continue); cela reste un moteur de règles, pas un LLM ni une compréhension universelle.
5. **Contrôle du téléphone** : lancement de certaines apps; les réglages sensibles demandent encore des actions explicites Android et ne sont pas tous contrôlables directement.
6. **Mémoire persistante locale** : notes et connaissances enseignées stockées dans SQLite, séparément des messages de conversation. Effacer les messages conserve le titre et les connaissances apprises; la base d'apprentissage n'est pas effacée.
7. **Base de connaissances évolutive** : faits initiaux et apprentissages ajoutés par l'utilisateur. Exemples : « On dit bonjour en espagnol : hola », « Bonjour en espagnol se dit hola » ou « Apprends que capitale du Pérou = Lima ». Pour interroger ensuite : « Comment dit-on bonjour en espagnol ? ».
8. **Calculs plus avancés** : parenthèses, priorités, puissances, fonctions, racines, constantes π/e, modulo, trigonométrie (degrés), logarithmes; calcul numérique, pas encore calcul symbolique complet.
9. **Raisonnement élémentaire** : explications de lois et relations scientifiques et réponses transparentes quand le savoir local ne suffit pas. Pas encore raisonnement général comparable à un grand modèle.
10. **Voix de style JARVIS** : TTS français du téléphone avec réglage de pitch/vitesse, préférant une voix locale quand Android en propose. La voix exacte du film ne peut pas être promise et la qualité dépend du moteur/voix installée.

## Dépendances / démarrage
- Android Gradle, Java 17, Vosk Android et JNA.
- L'utilisateur doit télécharger le modèle Vosk français depuis le bouton de l'app puis activer le service d'écoute et autoriser le microphone.
- Le moteur TTS utilise les voix disponibles dans les paramètres Android. Une voix cinématographique exacte nécessiterait un modèle vocal distinct.

## Limites
Cette version est un prototype. Une compilation verte signifie seulement que l'APK est construit; elle ne garantit pas que wake word, micro permanent, TTS local ou chaque commande fonctionnent sur tous les téléphones. Les modèles locaux plus gros et une encyclopédie exhaustive demandent ensuite une architecture dédiée et beaucoup de RAM/espace.

## Interface et historiques
- Interface sombre bleu nuit / cyan inspirée d'un tableau de bord de science-fiction, avec un noyau central JARVIS.
- Le panneau **HISTORIQUES** est masqué au démarrage et s'ouvre avec son bouton.
- Chaque historique garde son titre. Le bouton **Vider** efface les messages de la conversation sans effacer son titre ni la table `learned`.
- L'icône Android personnalisée est définie dans `app/src/main/res/drawable/ic_jarvis.xml`.

## Limite importante de l'apprentissage
L'apprentissage est un **stockage local de faits et de réponses**, pas un réentraînement des paramètres d'un modèle d'intelligence artificielle. Il fonctionne hors ligne et les faits restent sur le téléphone tant que les données de l'application ne sont pas effacées ou que l'application n'est pas désinstallée.
