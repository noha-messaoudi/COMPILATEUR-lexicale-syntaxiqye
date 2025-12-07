/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Compilateurrr;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class SyntaxParser {

    private Token[] tokens;
    private int i;
    private Token tc;
    private boolean test = true;
    private final List<String> errors = new ArrayList<>();
    private int line;

    public SyntaxParser(Token[] tokens) {
        this.tokens = tokens;
        this.i = 0;
        this.tc = tokens.length > 0 ? tokens[0] : new Token("EOF", "EOF");
    }

    private void avancer() {
        i++;
        tc = (i < tokens.length && tokens[i] != null) ? tokens[i] : new Token("EOF", "EOF");
    }

    private void erreur(String message) {
        Token t = tc;
        if (t != null) {
            String msg = "Erreur syntaxique sur le mot '" + t.value + "' : " + message;
            System.err.println(msg);
            errors.add(msg);
        } else {
            String msg = "Erreur syntaxique : " + message;
            System.err.println(msg);
            errors.add(msg);
        }
        test = false;
       
    }




    public void Z() {
        Program();
        if (tc.type.equals("EOF") && test) {
            System.out.println("Analyse acceptée ");
        } else {

            System.out.println("Fin de chaîne inattendue | dernier token: " + tc.type + " : " + tc.value);

        }
    }

    // Grammaire
    private void Program() {
        ClassDecl();
    }

    private void ClassDecl() {
        if (motCourant("public")) {
            motCle("public");
        }
        motCle("class");
        identificateur();
        symbole("{");
        MemberDeclList();
        symbole("}");
    }

    private void MemberDeclList() {
        while (!motCourant("}") && !tc.type.equals("EOF")) {
            int startIndex = i;
            MemberDecl();
            if (i == startIndex) {
                avancer();
            }
        }
    }

    private void MemberDecl() {
        if (tc.value.equals("public")) {
            // Vérifier si c'est une méthode (public static void ...)
            if (tokens[i + 1] != null && tokens[i + 1].value.equals("static")) {
                MethodDecl();
            } else {
                FieldDecl();
            }
        } else if (tc.value.equals("private") || tc.value.equals("protected")
                || tc.value.equals("int") || tc.value.equals("double") || tc.value.equals("char")
                || tc.value.equals("String") || tc.value.equals("boolean")) {
            FieldDecl();
        } else {
            erreur("Déclaration de membre non reconnue");
           
        }
    }

    private void FieldDecl() {
        Visibility();
        Type();
        identificateur();
        if (motCourant("=")) {
            symbole("=");
            Expression();
        }
        if (motCourant(";")) {
            symbole(";");
        } else {
            erreur("symbole ; attendu");
      
            // resync: consommer jusqu'au prochain sep ou fin
            while (!tc.value.equals(";") && !tc.value.equals("}") && !tc.type.equals("EOF")) {
                avancer();
            }
            if (tc.value.equals(";")) {
                avancer();
            }
        }
    }

    private void MethodDecl() {
        motCle("public");
        motCle("static");
        motCle("void");
        identificateur();
        symbole("(");
        ParamList();
        symbole(")");
        symbole("{");
        StmtList();
        symbole("}");
    }

    private void ParamList() {
        if (tc.value.equals("String")) {
            motCle("String");
            // autorise String[] nom
            if (motCourant("[")) {
                symbole("[");
                symbole("]");
            }
            identificateur();
            while (motCourant(",")) {
                symbole(",");
                Type();
                identificateur();
            }
        } else if (tc.value.equals("int") || tc.value.equals("double")
                || tc.value.equals("char") || tc.value.equals("String")
                || tc.value.equals("boolean")) {
            Type();
            identificateur();
            while (motCourant(",")) {
                symbole(",");
                Type();
                identificateur();
            }
        } // vide accepté
    }

    private void StmtList() {
        while (!motCourant("}") && !motCourant("break") && !motCourant("case")
                && !motCourant("default") && !tc.type.equals("EOF")) {
            int start = i;
            Statement();
            if (i == start) {
                avancer();
            }
        }
    }

    private void Statement() {
        if (tc.value.equals("int") || tc.value.equals("double") || tc.value.equals("char")
                || tc.value.equals("String") || tc.value.equals("boolean")) {
            VarDecl();
        } else if (tc.type.equals("IDENTIFIER")) {
            // Ambiguïté : soit AssignStmt, soit CallStmt, soit PrintStmt
            if (tokens[i + 1] != null && tokens[i + 1].value.equals("=")) {
                AssignStmt();
            } else if (tokens[i + 1] != null && tokens[i + 1].value.equals("(")) {
                CallStmt();
            } else if (tokens[i + 1] != null && tokens[i + 1].value.equals(".")) {
                PrintStmt();
            } else {
                erreur("Instruction non reconnue");
            }
        } else if (tc.value.equals("if")) {
            CompareStmt();
        } else if (tc.value.equals("switch")) {
            SwitchStmt();
        } else {
            erreur("Instruction non reconnue");
        }
    }

    private void CallStmt() {
        identificateur();
        symbole("(");
        ArgList();
        symbole(")");
        symbole(";");
    }

    private void ArgList() {
        if (!motCourant(")")) {
            Expression();
            while (motCourant(",")) {
                symbole(",");
                Expression();
            }
        }
    }

    private void PrintStmt() {
        identificateur(); // System
        symbole(".");
        identificateur(); // out
        symbole(".");
        identificateur(); // println
        symbole("(");
        Expression();
        symbole(")");
        symbole(";");
    }

    private void VarDecl() {
        Visibility();
        Type();
        identificateur();
        if (motCourant("=")) {
            symbole("=");
            Expression();
        }
        symbole(";");
    }

    // Visibility → "public" | "private" | "protected" | VIDE
    private void Visibility() {
        if (tc.value.equals("public") || tc.value.equals("private") || tc.value.equals("protected")) {
            avancer();
        } else if (tc.type.equals("IDENTIFIER")) {
            // mot ressemblant à un identificateur mais pas un mot-clé valide
            erreur("mot-clé de visibilité invalide");
            avancer(); // avancer pour ne pas bloquer
           
        }
        // sinon VIDE accepté (pas de visibilité)
    }

    private void AssignStmt() {
        identificateur();
        symbole("=");
        Expression();
        symbole(";");
    }

    private void CompareStmt() {
        motCle("if");
        symbole("(");
        Expression();
        CompareOp();
        Expression();
        symbole(")");
        symbole("{");
        StmtList();
        symbole("}");
    }

    private void SwitchStmt() {
        motCle("switch");
        symbole("(");
        identificateur();
        symbole(")");
        symbole("{");
        CaseList();
        symbole("}");
    }

    private void CaseList() {
        while (motCourant("case")) {
            CaseStmt();
        }
        if (motCourant("default")) {
            DefaultStmt();
        }
    }

    private void CaseStmt() {
        motCle("case");
        Expression(); // constante
        symbole(":");
        StmtList();
        motCle("break");
        symbole(";");
    }

    private void DefaultStmt() {
        motCle("default");
        symbole(":");
        StmtList();
    }

    private void Expression() {
        Term();
        while (motCourant("+")) {
            symbole("+");
            Term();
        }
    }

    private void Term() {
        if (tc.type.equals("IDENTIFIER") || tc.type.equals("NUMBER") || tc.type.equals("STRING")) {
            avancer();
        } else if (tc.value.equals("true") || tc.value.equals("false")) {
            avancer();
        } else {
            erreur("Expression attendue");
            // resync minimal: avancer d'un token pour éviter blocage
            avancer();
        }
    }

    private void Type() {
        if (tc.value.equals("int") || tc.value.equals("double") || tc.value.equals("char")
                || tc.value.equals("String") || tc.value.equals("boolean")) {
            avancer();
        } else {
            erreur("Type attendu");
            // resync: avancer
            avancer();
           
        }
    }

    private void CompareOp() {
        if (tc.value.equals("==") || tc.value.equals("<") || tc.value.equals(">")
                || tc.value.equals("<=") || tc.value.equals(">=") || tc.value.equals("!=")) {
            avancer();
        } else {
            erreur("Opérateur de comparaison attendu");
            avancer();
           
        }
    }

    // Utilitaires de lecture “mot/token”
    private void motCle(String mot) {
        if (tc.value.equals(mot)) {
            avancer();
        } else {
            erreur("mot-clé " + mot + " attendu");
            avancer(); // avance pour ne pas rester bloqué
         
        }
    }

    private boolean motCourant(String mot) {
        return tc.value.equals(mot);
    }

    private void symbole(String s) {
        if (tc.value.equals(s)) {
            avancer();
        } else {
            erreur("symbole " + s + " attendu");
            avancer();
            
        }
    }

    private void identificateur() {
        if (tc.type.equals("IDENTIFIER")) {
            avancer();
        } else {
            erreur("identificateur attendu");
            avancer();
           
        }
    }
}
