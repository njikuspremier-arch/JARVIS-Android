package com.jarvis.offline;

import java.util.Locale;

/** Extra offline conversational intents. Rule based; does not claim generative-LLM reasoning. */
public final class OfflineDialogue {
    private OfflineDialogue() {}

    public static String answer(String normalized, String previousTopic) {
        if (normalized == null) return null;
        String q = normalized.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return null;

        if (contains(q, "plus simplement", "explique simplement", "en termes simples", "facilement")) {
            String topic = cleanTopic(previousTopic);
            String fact = OfflineKnowledge.answer(topic);
            if (fact != null) return "Version simple de « " + topic + " » : " + simplify(fact);
            return "Je peux simplifier une explication si je retrouve le sujet. Reformule le sujet en quelques mots, par exemple : « explique la photosynthèse simplement ».";
        }
        if (contains(q, "donne un exemple", "des exemples", "exemple concret", "illustre")) {
            String topic = cleanTopic(previousTopic);
            String fact = OfflineKnowledge.answer(topic);
            if (fact != null) return "Exemple pour « " + topic + " » : " + example(topic, fact);
            return "Je n'ai pas retrouvé le sujet de ta demande précédente. Demande par exemple : « donne un exemple de force ».";
        }
        if (contains(q, "resume", "résume", "en bref", "synthese", "synthèse")) {
            String topic = cleanTopic(previousTopic);
            String fact = OfflineKnowledge.answer(topic);
            if (fact != null) return "Résumé de « " + topic + " » : " + fact;
        }
        if (q.startsWith("quelle est la difference entre ") || q.startsWith("compare ")) {
            String pair = q.replaceFirst("^(quelle est la difference entre |compare )", "");
            String[] parts = pair.split("\\s+et\\s+", 2);
            if (parts.length == 2) {
                String a = OfflineKnowledge.answer(parts[0]);
                String b = OfflineKnowledge.answer(parts[1]);
                if (a != null && b != null) return "Comparaison :\n\n" + parts[0] + " : " + a + "\n\n" + parts[1] + " : " + b + "\n\nLa différence précise dépend de l'aspect à comparer; je peux approfondir un point.";
                return "Je peux comparer ces deux notions, mais je ne trouve pas encore assez de fiches fiables pour les deux. Précise leur domaine ou demande une définition de chacune.";
            }
        }
        if (q.startsWith("definition de ") || q.startsWith("definis ") || q.startsWith("définis ")) {
            String subject = q.replaceFirst("^(definition de |definis |définis )", "").trim();
            String fact = OfflineKnowledge.answer(subject);
            if (fact != null) return "Définition / explication de " + subject + " : " + fact;
        }
        if (contains(q, "que peux tu faire", "tes capacites", "tes capacités", "tes fonctions")) {
            return "Fonctions hors ligne : calcul numérique (priorités, parenthèses, puissances, factorielle, racines, trigonométrie, logarithmes et fonctions usuelles); fiches de savoirs embarquées; faits et notes enseignés conservés dans SQLite après suppression des messages; historique masqué avec titres conservés; suivi de relances et rappel de la dernière demande; lancement d'applications installées; recherche de contacts et ouverture du composeur; lecteur de musique locale; transcription Whisper Tiny multilingue forcée en français et mot-clé Hey Jarvis après téléchargement du modèle et autorisations. La recherche web ouvre le navigateur mais ne lit pas automatiquement les pages. Le moteur reste déterministe, pas un modèle génératif libre.";
        }
        return null;
    }

    private static boolean contains(String q, String... patterns) {
        for (String p : patterns) if (q.contains(p)) return true;
        return false;
    }
    private static String cleanTopic(String topic) {
        if (topic == null) return "";
        return topic.replaceAll("^(explique|definition|calcule|donne un exemple de)\\s*", "").trim();
    }
    private static String simplify(String text) {
        String t = text.replace("notamment", "par exemple")
                .replace("correspond à", "veut dire")
                .replace("contribue à", "aide à")
                .replace("généralement", "souvent");
        return t.length() > 650 ? t.substring(0, 647) + "..." : t;
    }
    private static String example(String topic, String fact) {
        String t = topic.toLowerCase(Locale.ROOT);
        if (t.contains("pythagore") || t.contains("triangle rectangle"))
            return "un triangle rectangle de côtés 3 et 4 a une hypoténuse de 5, car 3² + 4² = 5².";
        if (t.contains("pourcentage") || t.contains("fraction"))
            return "20 % de 150 = 150 × 20 / 100 = 30.";
        if (t.contains("force") || t.contains("poids"))
            return "un objet de masse 2 kg a un poids proche de 2 × 9,81 = 19,62 N près de la surface terrestre.";
        if (t.contains("vitesse"))
            return "si une personne parcourt 100 mètres en 20 secondes, sa vitesse moyenne est 100 / 20 = 5 m/s.";
        if (t.contains("photosynth"))
            return "une plante éclairée utilise de l'eau et du dioxyde de carbone pour fabriquer des sucres et libérer du dioxygène.";
        if (t.contains("adn") || t.contains("genetique"))
            return "une séquence d'ADN contient des instructions génétiques utilisées par les cellules pour produire notamment des ARN et des protéines.";
        return "la notion s'applique dans une situation réelle où les éléments décrits dans la fiche « " + topic + " » sont présents. Fiche de base : " + fact;
    }
}