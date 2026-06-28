package org.example.core;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * A Lexer (Lexikális Elemző) kizárólagos feladata, hogy 
 * a nyers karakterláncot értelmes szavakká (tokenekké) 
 * bontsa szét az operátorok és kulcsszavak alapján.
 */

public class Lexer {

    private final String ops = "==|!=|<=|>=|&&|\\|\\||[<>+\\-*/()=,\\.\\[\\]]";
    private final Pattern opPattern = Pattern.compile("^(" + ops + ")");

    public List<String> tokenize(String exprStr) {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();
        boolean inString = false;

        for (int i = 0; i < exprStr.length(); i++) {
            char c = exprStr.charAt(i);

            // String literálok kezelése 
            // (idézőjelek között minden egy token marad)
            if (c == '"') {
                inString = !inString;
                currentToken.append(c);
                if (!inString) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
                continue;
            }

            if (inString) {
                currentToken.append(c);
                continue;
            }

            // Operátorok vizsgálata regex-szel
            Matcher matcher = opPattern.matcher(exprStr.substring(i));
            if (matcher.find()) {
                if (currentToken.length() > 0) {
                    tokens.add(currentToken.toString().trim());
                    currentToken.setLength(0);
                }
                tokens.add(matcher.group(1));
                i += matcher.group(1).length() - 1;
                continue;
            }

            // Szóközök kezelése határolóként
            if (Character.isWhitespace(c)) {
                if (currentToken.length() > 0) {
                    tokens.add(currentToken.toString().trim());
                    currentToken.setLength(0);
                }
                continue;
            }

            currentToken.append(c);
        }

        if (currentToken.length() > 0) {
            tokens.add(currentToken.toString().trim());
        }

        // Kiszűri az esetleges üres tokeneket
        tokens.removeIf(String::isEmpty);
        return tokens;
    }
}