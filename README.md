# JARVIS Android v2

Assistant Android expérimental, en français.

## Fonctions intégrées dans le code v2
1. Mot d'activation « Hey Jarvis » via service de reconnaissance Vosk en premier plan (après téléchargement du modèle et démarrage manuel).
2. Reconnaissance française hors ligne par Vosk, modèle small français d'environ 41 Mo téléchargé au premier lancement.
3. Service d'écoute de fond avec notification Android. Le système peut l'arrêter; l'utilisateur doit le démarrer et autoriser le micro.
4. Réponses de commande améliorées, synonymes simples, retour honnête lorsqu'une réponse n'est pas dans le savoir local.
5. Ouverture d'applications courantes; les fonctions Android avancées nécessitent des permissions/API spécifiques et ne sont pas toutes disponibles.
6. Mémoire locale de notes et dernière réponse via SharedPreferences.
7. Petit noyau de connaissances scientifiques/mathématiques embarqué (gravité, photosynthèse, atome, lumière, Newton, Pythagore).
8. Calculs numériques étendus : parenthèses, priorités, puissances, racines, trigonométrie, logarithmes et fonctions usuelles.
9. Réponses explicatives structurées et méthode de raisonnement élémentaire; ce n'est pas un modèle général de raisonnement IA.
10. Base scientifique et technique initiale pouvant être étendue par fichiers de données, sans entraîner le modèle.

## Voix
JARVIS utilise la synthèse vocale française disponible sur l'appareil, avec vitesse et hauteur ajustées et préférence pour une voix française locale. Cela ne reproduit pas la voix originale de Marvel. La voix hors ligne dépend d'une voix installée dans Android.

## Limites à connaître
- Le modèle Vosk français est téléchargé séparément (environ 41 Mo); sa consommation en mémoire de fonctionnement est importante pour un téléphone à 2 Go de RAM physique. L'écoute continue peut ralentir l'appareil ou être stoppée par Android.
- La reconnaissance du mot-clé est un prototype et peut déclencher par erreur ou manquer des phrases.
- Le code ne contient pas encore de grand LLM local ni d'encyclopédie complète; les connaissances sont limitées aux réponses écrites dans l'app.
- L'app doit être testée sur le téléphone; un build réussi ne garantit pas que chaque fonctionnalité marche dans toutes les conditions.

## Compilation
GitHub Actions compile l'APK debug et le publie en artefact ZIP de workflow.
