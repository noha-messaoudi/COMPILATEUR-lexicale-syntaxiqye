/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Compilateurrr;



public class Token {
    public String type;
    public String value;
  
    private static Token[] tokens = new Token[1000];
    private static int tokenCount = 0;

    public Token(String type, String value) {
        this.type = type;
        this.value = value;
        
    }

    public static void addToken(String type, String value) {
        if (tokenCount >= tokens.length) {
            tokens = java.util.Arrays.copyOf(tokens, tokens.length * 2);
        }
        tokens[tokenCount++] = new Token(type, value);
    }

    public static Token[] getTokens() {
        return java.util.Arrays.copyOf(tokens, tokenCount);
    }

    public static void reset() {
        tokenCount = 0;
        tokens = new Token[1000];
    }

    public static void printTokens() {
        for (int i = 0; i < tokenCount; i++) {
            System.out.println(tokens[i].type + " : " + tokens[i].value);
        }
    }
}
