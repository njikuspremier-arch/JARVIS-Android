# Audit comparatif des capacités — Bella et JARVIS

Date de référence : 29 décembre 2026  
Dépôt audité : `njikuspremier-arch/JARVIS-Android`, branche `main`, version déclarée 3.6 / code 13.

## Limite de la comparaison Bella

Bella est ici l'assistant que l'utilisateur a décrit et testé dans ses échanges. Je n'ai ni son code source, ni sa documentation technique complète, ni un banc d'essai reproductible. Cette liste est donc une **comparaison fonctionnelle des capacités rapportées**, pas une certification de toutes les capacités internes de Bella. « Bella semble faire » ne signifie pas que chaque fonction est validée dans toutes les conditions.

## Inventaire de Jarvis vérifié dans le dépôt

| Domaine | Présent dans le code | Limites / validation |
|---|---|---|
| Chat en français | Interface conversationnelle et traitement de commandes/réponses | Compréhension surtout basée sur règles et routage; pas un LLM local généraliste |
| Base de connaissances hors ligne | Fiches statiques et réponses enregistrées | Corpus limité; ne remplace pas une encyclopédie ni un raisonnement général |
| Apprentissage durable | SQLite stocke prompts, réponses, faits et mots-clés | Apprentissage par mémorisation/recherche, pas entraînement du modèle |
| Historique | Conversations, titres, messages; panneau d'historiques; vider les messages garde le titre | UX et restauration à tester sur appareil |
| Reformulation / normalisation | Normalisation française, accents et variantes de commandes | Tolérance aux erreurs et compréhension contextuelle non comparables à un modèle génératif |
| Calculs | Parser arithmétique, BigInteger pour entiers et puissances; fonctions usuelles en double | Pas un CAS symbolique complet; fractions et fonctions utilisent double |
| Reconnaissance vocale | Whisper Tiny multilingue réglé en français, modèle téléchargé séparément | Performance accent/bruit et stabilité à tester sur téléphone |
| « Hey Jarvis » | Service microphone foreground, recherche du mot-clé par fenêtres audio | Fenêtres 5 s pouvant couper la phrase; permissions/batterie Android; pas garanti en permanence |
| Voix de réponse | TTS Android français, réglage de pitch/vitesse | Pas de voix de film; voix masculine dépend du moteur installé et du choix disponible |
| Recherche web / IA cloud | Gemini et Google Search grounding selon configuration | Internet + clé/API; pas de cerveau cloud autonome sans configuration |
| Contacts | Recherche de contacts | Permission nécessaire; résultats ambigus à gérer |
| Appels | Lance le composeur avec numéro | Android peut imposer une action/confirmation; appel automatique non garanti |
| Lancement d'applications | Intentions/noms pour apps détectables | Pas de contrôle universel des applications ni de toutes leurs fonctions |
| Musique locale | Ouvre/route vers la lecture locale selon la commande prise en charge | Pas un lecteur musical universel intégré |
| Rappels | Planification locale par AlarmManager et notification | Parsing français limité à formats de durée; restrictions Android et redémarrage à tester |
| Interface JARVIS | HUD bleu nuit/cyan, icône, commandes, historique | Style fonctionnel, pas d'interface animée/voix de film |
| Contrôle système | Quelques actions via intents/permissions | Pas d'arrêt complet du téléphone ni de contrôle privilégié sans API/permission adaptée |

## Capacités de Bella rapportées dans les échanges

L'utilisateur a rapporté ou attendu de Bella :
- conversation plus naturelle et fluide, compréhension des formulations libres et fautes;
- réponses générales plus étendues, logique et raisonnement sur des questions inconnues;
- continuité contextuelle de la conversation et mémoire des éléments personnels;
- recherche ou accès Internet et capacité à répondre à partir de l'information trouvée;
- ouverture d'applications et commandes Android;
- interactions vocales et identité/personnalité d'assistant;
- capacité à effectuer certaines actions système, notamment une demande d'extinction du téléphone.

Certaines fonctions ont été décrites sans inventaire exhaustif ni tests documentés; elles sont considérées comme **rapportées**, pas comme vérifiées techniquement.

## Écart de connaissance et verdict

**Jarvis n'atteint pas encore Bella en connaissances générales, dialogue naturel ou raisonnement.** Sa base hors ligne est finie et le code actuel n'embarque pas de modèle de langage généraliste local. Le stockage SQLite lui permet de retenir des faits fournis, mais n'augmente pas spontanément sa connaissance générale. Gemini connecté peut améliorer les réponses si la clé et le grounding fonctionnent, mais cela ne constitue pas une parité hors ligne.

## Avantages distinctifs de Jarvis déjà présents ou envisageables

Déjà présents dans le dépôt :
- architecture offline-first avec fiches et faits persistants;
- séparation mémoire apprise / historique de chat;
- calcul entier exact de très grande taille et puissances;
- commandes Android, rappels locaux et historique;
- choix d'une IA cloud et recherche web dans l'application;
- commande vocale de réveil (encore à fiabiliser).

Pistes capables de le rendre réellement plus performant :
1. **Cerveau hybride à routage explicite** : local pour actions, mémoire et calculs; IA cloud pour raisonnement et savoirs récents; repli hors ligne clair.
2. **Modèle de langage local compact quantifié** : dialogue/raisonnement hors Internet, à évaluer sur la RAM réelle et les temps de réponse de l'Infinix Smart 10 HD.
3. **Moonshine Tiny FR correctement converti et intégré** : alternative ASR potentielle, mais aucun résultat fiable avant pipeline compatible, intégration et tests réels.
4. **Mémoire structurée avec recherche sémantique** : faits, préférences, projets et contexte récupérés par pertinence; effacement contrôlé sans perdre les connaissances explicitement conservées.
5. **Outils vérifiables** : calculateur, recherche web avec sources, calendrier/rappels, contacts, applications et actions Android; confirmations adaptées aux restrictions système.
6. **Compréhension française robuste** : fautes, synonymes, formulations longues, clarification d'ambiguïtés et suivi de plusieurs tours.
7. **Banc de tests de parité** : mêmes prompts/commandes testés sur Bella et Jarvis, réponses notées sur justesse, compréhension, actions, mémoire, vitesse et offline.
8. **Voix masculine indépendante du TTS Android par défaut** : moteur français hors ligne et vérification que l'app utilise réellement la voix choisie.
9. **Tests de stabilité sur le téléphone cible** : réveil, microphone, permissions, batterie, lancement d'apps, appels, notifications, modèles téléchargés, plantages et mémoire.

## Statut de correction

Cet audit met en évidence les limites, corrige la version/minSdk incohérents dans le README et a corrigé un bug de correspondance des mots-clés hors ligne : le texte était normalisé sans accents, alors que plusieurs tests de connaissances recherchaient encore des termes accentués. La fonction de recherche vérifie maintenant le texte normalisé et la formulation originale. Il ne prétend pas que les pistes 1 à 9 sont déjà implémentées. Le dépôt ne contient pas encore de résultat de test sur l'appareil utilisateur pour valider la stabilité et la qualité vocale.
