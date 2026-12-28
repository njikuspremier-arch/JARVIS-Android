package com.jarvis.offline;

import java.util.Locale;

public final class MathExpression {
    private MathExpression() {}

    /** Exact integer arithmetic for arbitrarily large integers and non-negative powers. */
    public static java.math.BigInteger evalInteger(String input) {
        String s = input.toLowerCase(Locale.ROOT).trim()
                .replaceFirst("^(calcule|calcul|résous|resous|combien font|résultat|resultat)\\s*", "")
                .replace("×", "*").replace("÷", "/")
                .replaceAll("multiplié par|multiplie par|fois", "*")
                .replaceAll("divisé par|divise par", "/")
                .replaceAll("\\bplus\\b", "+").replaceAll("\\bmoins\\b", "-")
                .replaceAll("\\s+", "").replace(",", ".");
        if (!s.matches("[0-9+*^()\\-]+")) return null;
        try {
            IntegerParser p = new IntegerParser(s);
            java.math.BigInteger value = p.expr();
            if (p.pos != s.length()) return null;
            return value;
        } catch (RuntimeException ex) { return null; }
    }

    private static final class IntegerParser {
        final String s; int pos;
        IntegerParser(String s) { this.s=s; }
        boolean eat(char c){if(pos<s.length()&&s.charAt(pos)==c){pos++;return true;}return false;}
        java.math.BigInteger expr(){java.math.BigInteger v=term();while(true){if(eat('+'))v=v.add(term());else if(eat('-'))v=v.subtract(term());else return v;}}
        java.math.BigInteger term(){java.math.BigInteger v=unary();while(eat('*'))v=v.multiply(unary());return v;}
        java.math.BigInteger unary(){if(eat('+'))return unary();if(eat('-'))return unary().negate();return power();}
        java.math.BigInteger power(){java.math.BigInteger v=primary();if(eat('^')){java.math.BigInteger e=unary();if(e.signum()<0||e.bitLength()>31||e.intValue()>10000)throw new ArithmeticException("Exposant trop élevé");v=v.pow(e.intValue());}return v;}
        java.math.BigInteger primary(){if(eat('(')){java.math.BigInteger v=expr();if(!eat(')'))throw new IllegalArgumentException("Parenthèse");return v;}int start=pos;while(pos<s.length()&&Character.isDigit(s.charAt(pos)))pos++;if(start==pos)throw new IllegalArgumentException("Nombre");return new java.math.BigInteger(s.substring(start,pos));}
    }

    public static double eval(String input) {
        String s = input.toLowerCase(Locale.ROOT).trim()
                .replaceFirst("^(calcule|calcul|résous|resous|combien font|résultat|resultat)\\s*", "")
                .replace("×", "*").replace("÷", "/")
                .replaceAll("multiplié par|multiplie par|fois", "*")
                .replaceAll("divisé par|divise par", "/")
                .replaceAll("\\bplus\\b", "+").replaceAll("\\bmoins\\b", "-")
                .replace(" ", "").replace(",", ".")
                .replaceAll("(?<=\\d)x(?=\\d)", "*")
                .replaceAll("(?<=\\d)(?=\\()", "*")
                .replaceAll("(?<=\\))(?=\\d|[a-z])", "*")
                .replaceAll("(?<=\\d)(?=pi\\b)", "*")
                .replaceAll("(?<=pi)(?=\\d|\\()", "*");
        Parser p = new Parser(s);
        double value = p.expr();
        if (p.pos < s.length()) throw new IllegalArgumentException("Expression invalide");
        if (!Double.isFinite(value)) throw new ArithmeticException("Résultat non fini");
        return value;
    }

    private static final class Parser {
        final String s;
        int pos;
        Parser(String s) { this.s = s; }

        boolean eat(char c) {
            if (pos < s.length() && s.charAt(pos) == c) { pos++; return true; }
            return false;
        }

        double expr() {
            double v = term();
            while (true) {
                if (eat('+')) v += term();
                else if (eat('-')) v -= term();
                else return v;
            }
        }

        double term() {
            double v = unary();
            while (true) {
                if (eat('*')) v *= unary();
                else if (eat('/')) v /= unary();
                else if (eat('%')) v %= unary();
                else return v;
            }
        }

        double unary() {
            if (eat('+')) return unary();
            if (eat('-')) return -unary();
            return power();
        }

        double power() {
            double v = primary();
            while (eat('!')) {
                if (v < 0 || v != Math.rint(v) || v > 170) throw new IllegalArgumentException("Factorielle définie ici pour les entiers de 0 à 170");
                double f = 1; for (int i = 2; i <= (int)v; i++) f *= i; v = f;
            }
            if (eat('^')) v = Math.pow(v, power());
            return v;
        }

        double primary() {
            if (eat('(')) {
                double v = expr();
                if (!eat(')')) throw new IllegalArgumentException("Parenthèse manquante");
                return v;
            }
            if (pos < s.length() && Character.isLetter(s.charAt(pos))) {
                int start = pos;
                while (pos < s.length() && Character.isLetter(s.charAt(pos))) pos++;
                String fn = s.substring(start, pos);
                if (fn.equals("pi")) return Math.PI;
                if (fn.equals("e")) return Math.E;
                if (!eat('(')) throw new IllegalArgumentException("Fonction attend une parenthèse");
                double x = expr();
                if (!eat(')')) throw new IllegalArgumentException("Parenthèse manquante");
                switch (fn) {
                    case "sqrt": return Math.sqrt(x);
                    case "cbrt": return Math.cbrt(x);
                    case "sinh": return Math.sinh(x);
                    case "cosh": return Math.cosh(x);
                    case "tanh": return Math.tanh(x);
                    case "abs": return Math.abs(x);
                    case "sin": return Math.sin(Math.toRadians(x));
                    case "cos": return Math.cos(Math.toRadians(x));
                    case "tan": return Math.tan(Math.toRadians(x));
                    case "asin": return Math.toDegrees(Math.asin(x));
                    case "acos": return Math.toDegrees(Math.acos(x));
                    case "atan": return Math.toDegrees(Math.atan(x));
                    case "ln": return Math.log(x);
                    case "log": return Math.log10(x);
                    case "exp": return Math.exp(x);
                    case "floor": return Math.floor(x);
                    case "ceil": return Math.ceil(x);
                    default: throw new IllegalArgumentException("Fonction inconnue : " + fn);
                }
            }
            int start = pos;
            while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
            if (start == pos) throw new IllegalArgumentException("Nombre attendu");
            return Double.parseDouble(s.substring(start, pos));
        }
    }
}
