/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Compilateurrr;

import static Compilateurrr.Compilateurrr.classify;
import static Compilateurrr.Compilateurrr.col;
import static Compilateurrr.Compilateurrr.inOperators;
import static Compilateurrr.Compilateurrr.inSeparators;
import static Compilateurrr.Compilateurrr.mat;
import static Compilateurrr.Compilateurrr.skipComment;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Main {

    public static void main(String[] args) {
        String code = "";

        // Lecture du fichier texte
        
          try (BufferedReader br = new BufferedReader(
        new InputStreamReader(
            new FileInputStream("src/compilateurrr/prgrm.txt"),
            StandardCharsets.UTF_8))) {

    String ligne;
    while ((ligne = br.readLine()) != null) {
        code += ligne + "\n";
    }

} catch (IOException e) {
    // tu peux ignorer ou logger silencieusement
}

 
        // Ajout du sentinelle #
        code = code + "#";

        boolean inString = false;
        int i = 0;
        int etat = 0;
        String mot = "";
        int line = 1; // compteur de lignes
        while (true) {
            char c = code.charAt(i);

// Fin de ligne LF
            if (c == '\n') {
                if (!mot.isEmpty()) {
                    Compilateurrr.classify(mot); // classer le dernier mot de la ligne
                    mot = "";
                }
                etat = 0;
                i++;
                line++; // préparer la prochaine ligne
                continue;
            }

            // ✅ Vérification de fin de chaîne
            if (c == '#') {
                Compilateurrr.classify(mot); // dernier mot accumulé

                // Si c'est le dernier caractère ajouté automatiquement → fin de fichier
                if (i == code.length() - 1) {
                    Token.addToken("EOF", "EOF"); // vrai EOF
                    break; // sortir de la boucle
                } else {
                    // Si l'utilisateur a écrit # dans son code → UNKNOWN
                    Token.addToken("UNKNOWN", "#");
                    i++;
                    continue;
                }
            }

// Début de chaîne
            if (!inString && c == '"') {
                if (!mot.isEmpty()) {
                    Compilateurrr.classify(mot);
                    mot = "";
                }
                inString = true;
                mot = "\""; // commence la chaîne
                i++;
                continue;
            }

// Lecture de chaîne
            if (inString) {
                mot += c;
                // gérer les échappements
                if (c == '\\' && i + 1 < code.length()) {
                    mot += code.charAt(i + 1);
                    i += 2;
                    continue;
                }
                // fin de chaîne
                if (c == '"' && mot.length() > 1) {
                    Token.addToken("STRING", mot);
                    mot = "";
                    inString = false;
                }
                i++;
                continue;
            }

            int oldI = i;
            i = skipComment(code, i);
            for (int k = oldI; k < i; k++) {
                if (code.charAt(k) == '\n') {
                    line++;
                }
            }

// ⚠️ Ici on ne redéclare pas char c, on le réutilise
            if (i >= code.length()) {
                break;
            }
            c = code.charAt(i);

            int colonne = col(c);
            int suivant = mat[etat][colonne];

            if (inOperators(c)) {
                classify(mot);
                mot = "";

                // Vérifier les opérateurs composés
                if (c == '=' && i + 1 < code.length() && code.charAt(i + 1) == '=') {
                    Token.addToken("OPERATOR", "==");
                    i += 2; // avancer de deux caractères
                } else if (c == '!' && i + 1 < code.length() && code.charAt(i + 1) == '=') {
                    Token.addToken("OPERATOR", "!=");
                    i += 2;
                } else if (c == '<' && i + 1 < code.length() && code.charAt(i + 1) == '=') {
                    Token.addToken("OPERATOR", "<=");
                    i += 2;
                } else if (c == '>' && i + 1 < code.length() && code.charAt(i + 1) == '=') {
                    Token.addToken("OPERATOR", ">=");
                    i += 2;
                } else if (c == '&' && i + 1 < code.length() && code.charAt(i + 1) == '&') {
                    Token.addToken("OPERATOR", "&&");
                    i += 2;
                } else if (c == '|' && i + 1 < code.length() && code.charAt(i + 1) == '|') {
                    Token.addToken("OPERATOR", "||");
                    i += 2;
                } else {
                    // opérateurs simples
                    Token.addToken("OPERATOR", String.valueOf(c));
                    i++;
                }

                etat = 0;
                continue;
            }

            if (inSeparators(c)) {
                if (!mot.isEmpty()) {
                    classify(mot);
                    mot = "";
                }
                Token.addToken("SEPARATOR", String.valueOf(c));
                etat = 0;
                i++;
                continue;
            }

            if (colonne == 4) {
                classify(mot);
                mot = "";
                etat = 0;
                i++;
                continue;
            }

            if (suivant == -1) {
                classify(mot);
                mot = "";
                etat = 0;
                i++;
                continue;
            }

            mot = mot + c;
            etat = suivant;
            i++;
        }
        // -----------------------------
        // APPEL DE L’ANALYSE SYNTAXIQUE
        // -----------------------------
        System.out.println("=== Analyse lexicale ===");
        Token.printTokens();
        // ✅ affiche type, valeur et la ligne

        SyntaxParser parser = new SyntaxParser(Token.getTokens());
        System.out.println("=== Analyse syntaxique ===");
        parser.Z(); // appel de l’axiome externe

    }
}
