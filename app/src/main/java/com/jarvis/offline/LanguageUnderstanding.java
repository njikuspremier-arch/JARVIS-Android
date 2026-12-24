package com.jarvis.offline;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Lightweight French query normalization for the rule/knowledge assistant.
 * This is an intent and typo helper, not a generative language model.
 */
public final class LanguageUnderstanding {
    private LanguageUnderstanding() {}

    public static String clean(String input) {
        if (input == null) return "";
        String s = input.toLowerCase(Locale.FRENCH).trim();
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        s = s.replaceAll("[’‘´]", "'");
        // Frequent speech-to-text / keyboard mistakes.
        s = s.replaceAll("\\b(jarvys|jervys|jarvisse)\\b", "jarvis");
        s = s.replaceAll("\\b(inteligence|inteligence) artificielle\\b", "intelligence artificielle");
        s = s.replaceAll("\\b(competance|competences|competent)\\b", "competence");
        s = s.replaceAll("\\b(comprandre|comprend|compren|comprention)\\b", "comprendre");
        s = s.replaceAll("\\b(raisonement|raisonner|raisonne)\\b", "raisonnement");
        s = s.replaceAll("\\b(conaissance|connaisance|connaissence)\\b", "connaissance");
        s = s.replaceAll("\\b(memoire|memoires|historique)\\b", "memoire");
        s = s.replaceAll("\\b(internet|inter net)\\b", "internet");
        s = s.replaceAll("\\b(calculer|calculler|calcul|calcule moi|fait le calcul)\\b", "calcule");
        s = s.replaceAll("\\b(ouvrir|ouvres|open|lancer|lance|demarre)\\b", "ouvre");
        s = s.replaceAll("\\b(c'est quoi|c quoi|qu'est ce que|quest ce que|que signifie|definition de)\\b", "definition");
        s = s.replaceAll("\\b(explique moi|peux tu expliquer|detaille|developpe)\\b", "explique");
        s = s.replaceAll("\\b(s'il te plait|stp|svp)\\b", "");
        s = s.replaceAll("\\b(combien vaut|combien fait)\\b", "combien font");
        s = s.replaceAll("\\b(sa veut dire|ca veut dire)\\b", "ça veut dire");
        s = s.replaceAll("\\b(rappel moi)\\b", "rappelle moi");
        s = s.replaceAll("\\b(peux-tu|peut tu|pourrais-tu|pourrait tu)\\b", "peux tu");
        s = s.replaceAll("\\b(dis moi|dit moi)\\b", "dis");
        s = s.replaceAll("\\b(repetes|repete|repeter)\\b", "répète");
        s = s.replaceAll("\\b(plus simplement|en termes simples|facilement)\\b", "simple");
        s = s.replaceAll("\\b(derniere|precedente) reponse\\b", "derniere reponse");
        s = s.replaceAll("(?<=\\d),(?=\\d)", ".");
        s = s.replaceAll("[!?.,;:]+", " ").replaceAll("\\s+", " ").trim();
        return s;
    }
}
