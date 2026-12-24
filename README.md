# JARVIS Android — version 2.2

Assistant vocal Android en français, inspiré du style JARVIS. Les fonctions ci-dessous sont des modules expérimentaux du code; elles doivent être validées sur appareil.

## Les dix axes convenus
1. **Mot-clé Hey Jarvis** : détection Vosk dans un service de premier plan, démarré manuellement.
2. **Reconnaissance vocale hors ligne** : modèle français Vosk téléchargé dans l'application. Le bouton microphone et le bouton Hey Jarvis utilisent maintenant le service Vosk; le téléchargement du modèle est distinct de l'APK.
3. **Écoute écran éteint / arrière-plan** : service Android avec notification permanente; Android et les fabricants peuvent arrêter le micro/service, l'app doit rester autorisée. La notification possède maintenant un bouton d’arrêt.
4. **Compréhension contextuelle** : normalisation des accents et variantes de saisie, suivi de relances simples (pourquoi, détaille, exemple, continue), recherche par mots-clés et tolérance à une faute de frappe limitée. Ce n'est pas une compréhension libre de type grand modèle de langage.
5. **Contrôle du téléphone** : lancement des applications courantes et recherche parmi les applications installées par leur nom; les réglages sensibles demandent encore des actions explicites Android et ne sont pas tous contrôlables directement.
6. **Mémoire persistante locale** : notes et connaissances enseignées stockées dans SQLite, séparément des messages de conversation. Effacer les messages conserve le titre et les connaissances apprises; la base d'apprentissage n'est pas effacée.
7. **Base de connaissances évolutive** : faits initiaux et apprentissages ajoutés par l'utilisateur. Exemples : « On dit bonjour en espagnol : hola », « Bonjour en espagnol se dit hola » ou « Apprends que capitale du Pérou = Lima ». Pour interroger ensuite : « Comment dit-on bonjour en espagnol ? ».
8. **Calculs numériques étendus** : parenthèses, priorités, puissances avec signe correctement priorisé, multiplication implicite (2(3+4), 2pi), opérations écrites en français (plus, moins, fois, multiplié/divisé par), factorielle (jusqu'à 170), racines carrée/cubique, fonctions trigonométriques en degrés, fonctions hyperboliques, logarithmes, exponentielle, constantes π/e et modulo. Ce moteur donne des résultats numériques; il ne remplace pas un logiciel de calcul formel pour les preuves, limites ou intégrales symboliques.
9. **Base hors ligne enrichie** : fiches françaises intégrées en biologie, chimie, physique, astronomie, mathématiques, informatique, sécurité numérique, géographie, grammaire et quelques traductions. La base peut être complétée par les faits enseignés par l'utilisateur. JARVIS indique ne pas savoir quand aucune correspondance fiable n'est trouvée.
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


## Mise à niveau 2.1
- Ajout de `OfflineKnowledge.java`, un corpus embarqué de fiches de connaissances consultable sans réseau. La recherche accepte les accents omis et une faute de frappe simple sur certains mots.
- Les connaissances enseignées restent dans SQLite et sont séparées des historiques. La recherche de faits appris exige désormais plusieurs mots-clés pour réduire les réponses hors sujet.
- Le calculateur est prioritaire sur les réponses générales, afin qu'une demande comme « calcule 2+2 » soit réellement évaluée. Ajouts : multiplication implicite, factorielle entière, racine cubique et fonctions hyperboliques.
- Version Android portée à 2.1 (versionCode 3).

## Modèles d'IA et limites matérielles
Aucun grand modèle génératif n'est embarqué dans cette version. Sur un appareil doté de 2 Go de RAM physique, charger un LLM généraliste local risquerait de provoquer lenteurs et arrêts mémoire; les modèles quantifiés demandent aussi un moteur natif compatible, une intégration et des tests propres à l'appareil. Le modèle Vosk est un modèle de reconnaissance vocale, pas un modèle de raisonnement ou de conversation. Le TTS reste fourni par les voix installées dans Android.


## Vérifications et corrections 2.2
- Le bouton microphone utilise maintenant Vosk local après autorisation Android, au lieu de déléguer la reconnaissance à l'assistant vocal système.
- La demande d'autorisation du microphone reprend automatiquement l'activation de l'écoute après accord.
- Le noyau JARVIS a une pulsation visuelle; la zone de saisie conserve son espace et la barre d'actions défile horizontalement.
- Les commandes de calcul reconnaissent aussi les opérations dites en français et les factorielles; la priorité du signe moins et des puissances a été corrigée.
- Le lancement d'applications recherche aussi dans les noms des applications installées.
- Le contrôle complet des paramètres Android, les appels aux contacts, la saisie universelle, le contrôle de musique locale et la recherche web avec synthèse ne sont pas tous implémentés dans cette branche.
- Aucun LLM conversationnel généraliste ni voix de film n'est inclus. La voix dépend du moteur TTS français installé sur Android; Vosk ne fait que reconnaître la parole.


## Extension des actions Android (mise à jour)
- **Recherche Internet à la demande** : « Cherche sur Internet … », « Google … » ou « Cherche en ligne … » ouvre une recherche navigateur. Quand la base hors ligne ne trouve pas de réponse, JARVIS propose une recherche web ou l'apprentissage du fait. Les pages ne sont pas encore lues/synthétisées automatiquement par Jarvis.
- **Contacts** : « Numéro de … » / « Contact … » cherche dans les contacts après demande de permission Android et présente les doublons pour choix.
- **Appels** : « Appelle … » ouvre le composeur avec le contact sélectionné; l'utilisateur confirme l'appel manuellement.
- **Musique locale** : « Ouvre musique », « Joue ma musique locale » ou « Mes morceaux » demande au lecteur audio Android de parcourir la bibliothèque locale.
- Ces actions complètent le dialogue hors ligne, les historiques masqués, l'apprentissage SQLite et le lancement d'applications déjà présents.

## Architecture hybride — état réel
- Le routage des demandes, la mémoire durable, les actions Android et le recours manuel au navigateur sont séparés en logique dans l'application.
- **Le vrai moteur génératif local (LLM) n'est pas encore intégré** : Vosk ne fait que la reconnaissance vocale, et la base OfflineKnowledge répond à des fiches/règles. La prochaine intégration doit embarquer un runtime GGUF/llama.cpp ou LiteRT-LM et un modèle quantifié, avec téléchargement/validation, limites de mémoire, arrêt propre et tests sur le téléphone.
- Sur un appareil avec 2 Go de RAM physique, il faut privilégier un modèle très petit (environ 0,3–0,5 milliard de paramètres quantifiés) et prévoir que les réponses seront moins fortes qu'un grand modèle cloud. Le modèle reste un téléchargement séparé de l'APK et peut occuper plusieurs centaines de Mo.
- **Aucun modèle IA conversationnel ni moteur de synthèse web n'est prétendu présent tant que le runtime et le modèle ne sont pas compilés et testés.**


## Phase « rattrapage des capacités conversationnelles »
Cette version enrichit l'assistant déterministe avant tout ajout de cerveau hybride :
- Normalisation française centralisée : accents, variantes courantes de commandes, erreurs de clavier/transcription fréquentes et synonymes de formulations.
- Suivi des demandes de continuation : « explique davantage », « pourquoi », « donne un exemple », « plus simplement », etc., avec rattachement au dernier sujet.
- Rappel du fil récent, dernière question et reformulation déjà présents, conservés.
- Conservation de la base de savoirs, mémoire durable enseignée, calcul numérique, voix/Vosk, historique, lancement d'applications, contacts, composeur, musique locale et recherche via navigateur.
- Le moteur reste basé sur des règles et une base de connaissances : la correction de phrases et le suivi de contexte améliorent l'interface conversationnelle, mais ne constituent pas une compréhension générale ni un raisonnement libre.
- L'exhaustivité par rapport à Bella ne peut pas être garantie sans son code ou une liste de fonctions vérifiable. Cette mise à jour vise les capacités observées et souhaitées, sans prétendre copier un modèle inaccessible.
