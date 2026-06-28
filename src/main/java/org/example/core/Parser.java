package org.example.core;

import org.example.expression.*;
import org.example.statement.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * A Parser (Szintaktikai Elemző) osztály felelős a forráskód értelmezéséért.
 * Két fő feladatot lát el:
 * 1. Lexikális elemzés (Tokenizálás):
 *   A karaktersorozatokat értelmes szavakká (tokenekké) bontja.
 * 2. Szintaktikai elemzés:
 *   A tokenekből Absztrakt Szintaxisfát (AST) épít
 *   a nyelvtani szabályok alapján.
 * A megvalósítás egy "Recursive Descent Parser" (Rekurzív leszálló elemző).
 */


public class Parser {

    // 1. rész: Kifejezés elemző (Expression Parser)
    private List<String> tokens;
    private int currentTokenIndex;
    private boolean inMultiLineComment = false;
    


    private Expression parseExpression(String exprStr) {
        Lexer lexer = new Lexer();
        this.tokens = lexer.tokenize(exprStr);
        this.currentTokenIndex = 0;
        return parseLogicalOr();
    }

    // VAGY (||) operátor feldolgozása (Leggyengébb prioritású)
    private Expression parseLogicalOr() {
        Expression left = parseLogicalAnd();
        while (currentTokenIndex < tokens.size()) {
            String token = tokens.get(currentTokenIndex);
            if (token.equals("||")) {
                currentTokenIndex++;
                Expression right = parseLogicalAnd();
                left = new LogicalExpression(left, token, right);
            } else {
                break;
            }
        }
        return left;
    }

    // ÉS (&&) operátor feldolgozása
    private Expression parseLogicalAnd() {
        Expression left = parseComparison();
        while (currentTokenIndex < tokens.size()) {
            String token = tokens.get(currentTokenIndex);
            if (token.equals("&&")) {
                currentTokenIndex++;
                Expression right = parseComparison();
                left = new LogicalExpression(left, token, right);
            } else {
                break;
            }
        }
        return left;
    }

    // Relációs operátorok (==, !=, <, >) feldolgozása
    private Expression parseComparison() {
        Expression left = parseAdditionSubtraction();
        while (currentTokenIndex < tokens.size()) {
            String token = tokens.get(currentTokenIndex);
            if (isComparisonOperator(token)) {
                currentTokenIndex++;
                Expression right = parseAdditionSubtraction();
                left = new ComparisonExpression(left, token, right);
            } else {
                break;
            }
        }
        return left;
    }

    private boolean isComparisonOperator(String token) {
        return token.equals("==") || token.equals("!=") || token.equals("<") ||
                token.equals("<=") || token.equals(">") || token.equals(">=");
    }

    // Összeadás és Kivonás (+, -)
    private Expression parseAdditionSubtraction() {
        Expression left = parseMultiplicationDivision();
        while (currentTokenIndex < tokens.size()) {
            String token = tokens.get(currentTokenIndex);
            if (token.equals("+")) {
                currentTokenIndex++;
                Expression right = parseMultiplicationDivision();
                left = new BinaryExpression(left, '+', right);
            } else if (token.equals("-")) {
                currentTokenIndex++;
                Expression right = parseMultiplicationDivision();
                left = new BinaryExpression(left, '-', right);
            } else {
                break;
            }
        }
        return left;
    }

    // Szorzás és Osztás (*, /)
    private Expression parseMultiplicationDivision() {
        Expression left = parsePrimary();
        while (currentTokenIndex < tokens.size()) {
            String token = tokens.get(currentTokenIndex);
            if (token.equals("*")) {
                currentTokenIndex++;
                Expression right = parsePrimary();
                left = new BinaryExpression(left, '*', right);
            } else if (token.equals("/")) {
                currentTokenIndex++;
                Expression right = parsePrimary();
                left = new BinaryExpression(left, '/', right);
            } else {
                break;
            }
        }
        return left;
    }


    private Expression parsePrimary() {
        if (currentTokenIndex >= tokens.size()) {
            throw new RuntimeException("Váratlan vége a kifejezésnek");
        }
        String token = tokens.get(currentTokenIndex);
        currentTokenIndex++;

        // Zárójelezett kifejezés
        if (token.equals("(")) {
            Expression expr = parseComparison();
            if (currentTokenIndex >= tokens.size() || !tokens.get(currentTokenIndex).equals(")")) {
                throw new RuntimeException("Szintaktikai hiba: Hiányzó ')'");
            }
            currentTokenIndex++;
            return expr;

          // Konzol bemenet olvasása
        } else if (token.equals("input")) {
            return new InputExpression();

        // A 'new' kulcsszó felismerése
        } else if (token.equals("new")) {
            String className = tokens.get(currentTokenIndex);
            currentTokenIndex++;
            if (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).equals("(")) {
                currentTokenIndex += 2; 
            }
            return new NewExpression(className);

          // Szöveges (String) literál felismerése
        } else if (token.startsWith("\"") && token.endsWith("\"")) {
            String strValue = token.substring(1, token.length() - 1);
            return new StringExpression(strValue);

          // Szám felismerése
        } else if (isNumeric(token)) {
            return new NumberExpression(Double.parseDouble(token));
            
        // Null felismerése    
        } else if (token.equals("null")) {
            return new NullExpression();

        // Tömb jel felismerése
        } else if (token.equals("[")) {
            List<Expression> elements = new ArrayList<>();
            
            if (currentTokenIndex < tokens.size() && !tokens.get(currentTokenIndex).equals("]")) {

                elements.add(parseLogicalOr());
                
                while (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).equals(",")) {
                    currentTokenIndex++;
                    elements.add(parseLogicalOr());
                }
            }
            
            if (currentTokenIndex >= tokens.size() || !tokens.get(currentTokenIndex).equals("]")) {
                throw new RuntimeException("Szintaktikai hiba: Hianyzik a lezaro ']' a tombnel!");
            }
            currentTokenIndex++;
            
            return new ArrayExpression(elements);

        } else {
            String name = token;

            // 1. Objektum mező vagy metódus (pl. auto.szin)
            if (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).equals(".")) {
                currentTokenIndex++;
                String propertyName = tokens.get(currentTokenIndex);
                currentTokenIndex++;
                
                if (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).equals("(")) {
                    currentTokenIndex++;
                    
                    List<Expression> args = new ArrayList<>();
                    if (!tokens.get(currentTokenIndex).equals(")")) {
                        args.add(parseLogicalOr());
                        while (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).equals(",")) {
                            currentTokenIndex++;
                            args.add(parseLogicalOr());
                        }
                    }
                    
                    if (currentTokenIndex >= tokens.size() || !tokens.get(currentTokenIndex).equals(")")) {
                        throw new RuntimeException("Szintaktikai hiba: Hianyzik a ')' a metodushivas utan!");
                    }
                    currentTokenIndex++; 

                    return new MethodCallExpression(name, propertyName, args);
                }

                return new GetExpression(name, propertyName);
            }


            // 2. Sima (globális) függvényhívás (pl. time() vagy print(x))
            if (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).equals("(")) {
                currentTokenIndex++;

                List<Expression> args = new ArrayList<>();
                if (!tokens.get(currentTokenIndex).equals(")")) {
                    args.add(parseLogicalOr());

                    while (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).equals(",")) {
                        currentTokenIndex++;
                        args.add(parseLogicalOr());
                    }
                }

                if (currentTokenIndex >= tokens.size() || !tokens.get(currentTokenIndex).equals(")")) {
                    throw new RuntimeException("Hianyzik a ')' a fuggveny utan: " + name);
                }
                currentTokenIndex++;
                return new CallExpression(name, args);
            }

            // 3. Tömb indexelés lekérdezése (pl. szamok[0])
            if (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).equals("[")) {
                currentTokenIndex++; // '[' átugrása
                
                Expression indexExpr = parseLogicalOr(); 
                
                if (currentTokenIndex >= tokens.size() || !tokens.get(currentTokenIndex).equals("]")) {
                    throw new RuntimeException("Szintaktikai hiba: Hianyzik a lezaro ']' az indexelesnel!");
                }
                currentTokenIndex++;
                
                return new IndexExpression(new VariableExpression(name), indexExpr);
            }

            return new VariableExpression(name);
        }
    }

    private static boolean isNumeric(String str) {
        if (str == null) return false;
        try { Double.parseDouble(str); return true; }
        catch (NumberFormatException e) { return false; }
    }

    // 2. rész: Parancs elemző (Statement Parser)
    private List<String> lines;
    private int currentLineIndex;


    public List<Statement> parse(String sourceCode) {
        this.lines = Arrays.asList(sourceCode.split("\n"));
        this.currentLineIndex = 0;
        return parseStatementBlock();
    }


    private List<Statement> parseStatementBlock(String... terminators) {
        List<Statement> statements = new ArrayList<>();

        while (currentLineIndex < lines.size()) {
            String line = lines.get(currentLineIndex).trim();

            // Kommentek levágása a sor végéről
            int commentIndex = line.indexOf("#");
            if (commentIndex != -1) {
                line = line.substring(0, commentIndex).trim();
            }

            // Terminátor (blokk lezárás) figyelése
            if (terminators != null && terminators.length > 0) {
                for (String terminator : terminators) {
                    if (line.equals(terminator)) {
                        return statements;
                    }
                }
            }
            currentLineIndex++;

            if (line.isEmpty()) {
                continue;
            }

            // Sorszám elmentése a hibakezeléshez
            int actualLineNumber = currentLineIndex;
            Statement stmt = null;

            // Kulcsszavak
            if (line.startsWith("if")) {
                stmt = parseIfStatement(line);
            }
            else if (line.startsWith("while")) {
                stmt = parseWhileStatement(line);
            }
            else if (line.startsWith("for")) {
                stmt = parseForStatement(line);
            }
            else if (line.startsWith("func ")) {
                stmt = parseFunctionStatement(line);
            }
            else if (line.startsWith("switch")) {
                stmt = parseSwitchStatement(line);
            } 
            else if (line.startsWith("class ")) {
                String className = line.replace("class ", "").replace("{", "").replace("}", "").trim();
                
                java.util.Map<String, org.example.statement.FunctionStatement> methods = new java.util.HashMap<>();

                if (line.contains("{") && !line.contains("}")) {
                    
                    List<Statement> classBody = parseStatementBlock("}");
                    
                for (Statement s : classBody) {
                    
                    Statement actualStmt = s;
                    
                    if (actualStmt.getClass().getSimpleName().equals("TrackedStatement")) {
                        actualStmt = ((TrackedStatement) actualStmt).getStatement(); 
                    }

                    if (actualStmt instanceof org.example.statement.FunctionStatement) {
                        org.example.statement.FunctionStatement fs = (org.example.statement.FunctionStatement) actualStmt;
                        methods.put(fs.getName(), fs);
                    } else {
                        String talaltTipus = (actualStmt == null) ? "null" : actualStmt.getClass().getSimpleName();
                        throw new RuntimeException("Hiba az osztalyban: '" + className + 
                            "'. Vart tipus: FunctionStatement, de ezt kaptam: " + talaltTipus);
                    }
                }
                    currentLineIndex++;
                }
                
                stmt = new ClassStatement(className, methods);
            
            } else {
                stmt = parseSimpleStatement(line);
            }

            statements.add(new TrackedStatement(stmt, actualLineNumber));
        }

        if (terminators != null && terminators.length > 0) {
            throw new RuntimeException("Szintaktikai hiba: Hiányzó lezárás: " + String.join(" vagy ", terminators));
        }

        return statements;
    }

    // IF elágazás elemzése
    private Statement parseIfStatement(String line) {

        Pattern ifPattern = Pattern.compile("^if\\s+(.*?)\\s*\\{$");
        Matcher matcher = ifPattern.matcher(line);

        if (!matcher.matches()) {
            throw new RuntimeException("Hibás 'if' szintaxis: '" + line + "'. Várt formátum (zárójelek nélkül): if feltétel {");
        }

        String conditionString = matcher.group(1);
        Expression condition = parseExpression(conditionString);

        List<Statement> thenBlock = parseStatementBlock("}", "} else {");
        List<Statement> elseBlock = null;

        if (currentLineIndex < lines.size()) {
            String stoppingLine = lines.get(currentLineIndex).trim();
            if (stoppingLine.contains("#")) stoppingLine = stoppingLine.substring(0, stoppingLine.indexOf("#")).trim();

            if (stoppingLine.equals("}")) {
                currentLineIndex++;
                if (currentLineIndex < lines.size()) {
                    String nextLine = lines.get(currentLineIndex).trim();
                    if (nextLine.contains("#")) nextLine = nextLine.substring(0, nextLine.indexOf("#")).trim();

                    if (nextLine.equals("else {")) {
                        currentLineIndex++;
                        elseBlock = parseStatementBlock("}");
                        currentLineIndex++;
                    }
                }
            }
            else if (stoppingLine.equals("} else {")) {
                currentLineIndex++;
                elseBlock = parseStatementBlock("}");
                currentLineIndex++;
            }
        }

        return new IfStatement(condition, thenBlock, elseBlock);
    }

    // WHILE ciklus elemzése (Zárójelek nélkül)
    private Statement parseWhileStatement(String line) {
        Pattern whilePattern = Pattern.compile("^while\\s+(.*?)\\s*\\{$");
        Matcher matcher = whilePattern.matcher(line);

        if (!matcher.matches()) {
            throw new RuntimeException("Hibás 'while' szintaxis: '" + line + "'. Várt formátum (zárójelek nélkül): while feltétel {");
        }

        String conditionString = matcher.group(1);
        Expression condition = parseExpression(conditionString);

        List<Statement> body = parseStatementBlock("}");

        currentLineIndex++;

        return new WhileStatement(condition, body);
    }

    // FOR ciklus elemzése
    private Statement parseForStatement(String line) {
        Pattern forPattern = Pattern.compile("^for\\s+(.*?)\\s*\\{$");
        Matcher matcher = forPattern.matcher(line);

        if (!matcher.matches()) {
            throw new RuntimeException("Hibás 'for' szintaxis: '" + line + "'. Várt formátum (zárójelek nélkül): for init; feltétel; léptetés {");
        }

        String content = matcher.group(1);
        String[] parts = content.split(";");

        if (parts.length != 3) {
            throw new RuntimeException("A 'for' ciklusnak pontosan 3 része kell legyen (init; feltétel; léptetés) ; elválasztva!");
        }

        // A for ciklus 3 részre szedése és külön elemzése
        String initStr = parts[0].trim();
        String condStr = parts[1].trim();
        String stepStr = parts[2].trim();
        Statement initStmt = parseSimpleStatement(initStr);
        Expression conditionExpr = parseExpression(condStr);
        Statement stepStmt = parseSimpleStatement(stepStr);

        List<Statement> body = parseStatementBlock("}");

        currentLineIndex++;

        return new ForStatement(initStmt, conditionExpr, stepStmt, body);
    }


    private Statement parseSimpleStatement(String line) {
        line = line.trim();

        // 1. Képernyőre írás (print)
        if (line.startsWith("print")) {
            String exprStr = line.substring(5).trim();
            return new PrintStatement(parseExpression(exprStr));
        }

        // 2. Ciklus vagy Switch megszakítása (break)
        if (line.equals("break")) {
            return new BreakStatement();
        }

        // 3. Visszatérés egy függvényből (return)
        if (line.startsWith("return")) {
            String exprStr = line.substring(6).trim();
            if (exprStr.isEmpty()) {
                // Sima "return" (érték nélkül)
                return new ReturnStatement(null);
            }
            return new ReturnStatement(parseExpression(exprStr)); // pl. "return x"
        }

        java.util.regex.Matcher arrayAssignMatcher = java.util.regex.Pattern.compile("^([a-zA-Z_][a-zA-Z0-9_]*)\\[(.*?)\\]\\s*=\\s*(.*)$").matcher(line);
        
        if (arrayAssignMatcher.matches()) {
            String arrayName = arrayAssignMatcher.group(1);
            String indexStr = arrayAssignMatcher.group(2);
            String exprStr = arrayAssignMatcher.group(3);
            
            return new IndexAssignStatement(arrayName, parseExpression(indexStr), parseExpression(exprStr));
        }


        // 4. Változó értékadások
        String[] parts = line.split("\\s+");

        if (parts.length >= 3) {
            if (parts[0].equals("var") && parts[2].equals("=")) {
                String varName = parts[1];
                String exprStr = String.join(" ", Arrays.copyOfRange(parts, 3, parts.length));
                return new VarAssignStatement(varName, parseExpression(exprStr));
            }
            else if (parts[1].equals("=")) {
                // Ez lehet "x" vagy "auto.szin"
                String varName = parts[0];
                String exprStr = String.join(" ", Arrays.copyOfRange(parts, 2, parts.length));
                
                // Ha a névben van pont, akkor az egy objektum mezője 
                // (SetStatement)
                if (varName.contains(".")) {
                    String[] objProp = varName.split("\\.");
                    String objectName = objProp[0];
                    String propertyName = objProp[1];
                    return new SetStatement(objectName, propertyName, parseExpression(exprStr));
                } 
                else {
                    return new VarAssignStatement(varName, parseExpression(exprStr));
                }
            }
        }

        // 5. Önálló metódus- vagy függvényhívások
        if (line.contains("(") && line.endsWith(")")) {
            return new ExpressionStatement(parseExpression(line));
        }

        throw new RuntimeException("Szintaktikai hiba: Ismeretlen parancs '" + line + "'");
    }

    // Saját függvény definiálásának elemzése
    private Statement parseFunctionStatement(String line) {
        java.util.regex.Matcher m = Pattern.compile("^func\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*\\((.*)\\)\\s*\\{$").matcher(line);
        if (!m.matches()) throw new RuntimeException("Hibas 'func' szintaxis: " + line);

        String name = m.group(1);
        String[] args = m.group(2).split(",");

        // Paraméterlista feldarabolása és tisztítása
        List<String> params = new ArrayList<>();
        for (String a : args) {
            if (!a.trim().isEmpty()) params.add(a.trim());
        }

        List<Statement> body = parseStatementBlock("}");
        currentLineIndex++;
        return new FunctionStatement(name, params, body);
    }

    // Switch case függvény
    private Statement parseSwitchStatement(String line) {
        Pattern switchPattern = Pattern.compile("^switch\\s+(.*?)\\s*\\{$");
        Matcher matcher = switchPattern.matcher(line);

        if (!matcher.matches()) {
            throw new RuntimeException("Hibás 'switch' szintaxis: " + line + ". Várt formátum: switch kifejezés {");
        }

        String conditionString = matcher.group(1);
        Expression condition = parseExpression(conditionString);

        java.util.Map<Expression, Statement> cases = new java.util.LinkedHashMap<>();
        Statement defaultBranch = null;

        while (currentLineIndex < lines.size()) {
            String caseLine = lines.get(currentLineIndex).trim();

            if (caseLine.equals("}")) {
                currentLineIndex++;
                break;
            }

            if (caseLine.startsWith("case ")) {
                currentLineIndex++;
                Pattern casePattern = Pattern.compile("^case\\s+(.*?)\\s*\\{$");
                Matcher caseMatcher = casePattern.matcher(caseLine);

                if (!caseMatcher.matches()) throw new RuntimeException("Hibás 'case' szintaxis: " + caseLine);

                Expression caseValue = parseExpression(caseMatcher.group(1));
                List<Statement> caseBody = parseStatementBlock("}");
                cases.put(caseValue, new BlockStatement(caseBody));
                currentLineIndex++;
            }
            else if (caseLine.startsWith("default {")) {
                currentLineIndex++;
                List<Statement> defaultBody = parseStatementBlock("}");
                defaultBranch = new BlockStatement(defaultBody);
                currentLineIndex++;
            }
            else if (caseLine.isEmpty()) {
                currentLineIndex++;
            }
            else {
                throw new RuntimeException("Váratlan sor a switch blokkban: " + caseLine);
            }
        }

        return new SwitchStatement(condition, cases, defaultBranch);
    }

}