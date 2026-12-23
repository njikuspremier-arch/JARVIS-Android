# JARVIS Android — version 2 prototype

Assistant vocal Android en français, inspiré du style JARVIS. Les fonctions ci-dessous sont des modules expérimentaux du code; elles doivent être validées sur appareil.

## Les dix axes convenus
1. **Mot-clé Hey Jarvis** : détection Vosk dans un service de premier plan, démarré manuellement.
2. **Reconnaissance vocale hors ligne** : modèle français Vosk téléchargé dans l'application. Le téléchargement du modèle est distinct de l'APK.
3. **Écoute écran éteint / arrière-plan** : service Android avec notification permanente; Android et les fabricants peuvent arrêter le micro/service, l'app doit rester autorisée. La notification possède maintenant un bouton d’arrêt.
4. **Compréhension plus souple** : gestion de commandes courantes et quelques formulations; pas de LLM ni compréhension universelle.
5. **Contrôle du téléphone** : lancement de certaines apps; les réglages sensibles demandent encore des actions explicites Android et ne sont pas tous contrôlables directement.
6. **Mémoire persistante locale** : note et dernière réponse en SharedPreferences; ce n'est pas une mémoire autobiographique complète.
7. **Base de connaissances embarquée** : faits initiaux sur sciences, physique, biologie et technologie, à enrichir.
8. **Calculs plus avancés** : parenthèses, priorités, puissances, fonctions, racines, constantes π/e, modulo, trigonométrie (degrés), logarithmes; calcul numérique, pas encore calcul symbolique complet.
9. **Raisonnement élémentaire** : explications de lois et relations scientifiques et réponses transparentes quand le savoir local ne suffit pas. Pas encore raisonnement général comparable à un grand modèle.
10. **Voix de style JARVIS** : TTS français du téléphone avec réglage de pitch/vitesse, préférant une voix locale quand Android en propose. La voix exacte du film ne peut pas être promise et la qualité dépend du moteur/voix installée.

## Dépendances / démarrage
- Android Gradle, Java 17, Vosk Android et JNA.
- L'utilisateur doit télécharger le modèle Vosk français depuis le bouton de l'app puis activer le service d'écoute et autoriser le microphone.
- Le moteur TTS utilise les voix disponibles dans les paramètres Android. Une voix cinématographique exacte nécessiterait un modèle vocal distinct.

## Limites
Cette version est un prototype. Une compilation verte signifie seulement que l'APK est construit; elle ne garantit pas que wake word, micro permanent, TTS local ou chaque commande fonctionnent sur tous les téléphones. Les modèles locaux plus gros et une encyclopédie exhaustive demandent ensuite une architecture dédiée et beaucoup de RAM/espace.
