/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package  Compilateurrr ;

/**
 *
 * @author InfoPro
 */


public class Compilateurrr {

    static String[] keywords = {
        "final","String","package","import","public","static","private","class","return","int","double","char",
        "if","else","for","switch","case","break","default","while","do","void","new",
        "float","boolean","catch","try","extends","protected","super","this","implements",
        "false","true","interface","enum","abstract","null","throw","throws","instanceof"
    };

    static String[] customKeywords = {"noha", "messaoudi"};

    static char[] operators = {'+', '-', '*', '/', '%', '=', '<', '>', '!', '&', '|'};
    static char[] separators = {';', '{', '}', '(', ')', '[', ']', ',', '.', ':'};
            // -----------------------------
    // MATRICE de transitions
    // colonnes : 0=lettre, 1=chiffre, 2=guillemet, 3=underscore, 4=espace, 5=autres
    // -----------------------------
    static int[][] mat = {
        {1, 5, 3, 1, -1, -1}, 
        {1, 1, -1, 1, 2, -1}, 
        {1, 1, -1, 1, 2, -1}, 
        {3, 3, 4, 3, -1, -1}, 
        {1, -1, -1, -1, -1, -1},
        {1, 5, -1, -1, -1, -1} 
    };
    private static int line;

    // -----------------------------
    // Fonction col() 
    // -----------------------------
    static int col(char c) {
        if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
            return 0; // lettre
        }
        if (c >= '0' && c <= '9') {
            return 1; // chiffre
        }
        if (c == '"') {
            return 2; // guillemet
        }
        if (c == '_') {
            return 3; // underscore
        }
        if (c == ' ' || c == '\t' || c == '\n') {
            return 4; // espace
        }
        return 5; // autres
    }

;

    static boolean inOperators(char c) {
        for (char op : operators) if (op == c) return true;
        return false;
    }

    static boolean inSeparators(char c) {
        for (char s : separators) if (s == c) return true;
        return false;
    }

    static boolean inKeywords(String w) {
        for (String k : keywords) if (k.equals(w)) return true;
        for (String k : customKeywords) if (k.equals(w)) return true;
        return false;
    }
   

 

static int skipComment(String code, int i) {
        // commentaire ligne //
        if (i < code.length() - 1 && code.charAt(i) == '/' && code.charAt(i + 1) == '/') {
            i += 2;
            while (i < code.length() && code.charAt(i) != '\n') {
                i++;
                
            }
            return i;
        }
        // commentaire bloc /* ... */
        if (i < code.length() - 1 && code.charAt(i) == '/' && code.charAt(i + 1) == '*') {
            i += 2;
            while (i < code.length() - 1) {
                if (code.charAt(i) == '*' && code.charAt(i + 1) == '/') {
                    i += 2;
                    break;
                }
                i++;
            }
            return i;
        }
        return i;
    }

    // Classification finale d’un mot complet
    static void classify(String mot) {
      
        if (mot == null || mot.isEmpty()) return;

        // Chaîne (entourée de guillemets)
        if (mot.length() >= 2 && mot.charAt(0) == '"' && mot.charAt(mot.length() - 1) == '"') {
           
            Token.addToken("STRING", mot);
            return;
        }

        // Nombre entier
        boolean allDigits = true;
        for (int k = 0; k < mot.length(); k++) {
            if (!Character.isDigit(mot.charAt(k))) { allDigits = false; break; }
        }
        if (allDigits) {
            Token.addToken("NUMBER", mot);
            return;
        }

        // Mots-clés
        if (inKeywords(mot)) {
            Token.addToken("KEYWORD", mot);
            return;
        }

        // Identifiant
        Token.addToken("IDENTIFIER", mot );
    }

    // Classification ponctuelle d’un caractère isolé
    static void classifyChar(char c) {
        if (inOperators(c)) {
            Token.addToken("OPERATOR", String.valueOf(c));
            return;
        }
        if (inSeparators(c)) {
            Token.addToken("SEPARATOR", String.valueOf(c));
            return;
        }
        if (Character.isWhitespace(c)) {
            return; // ignore
        }
        Token.addToken("UNKNOWN", String.valueOf(c));
    }
}

