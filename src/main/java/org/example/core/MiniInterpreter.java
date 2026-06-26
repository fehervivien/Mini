package org.example.core;

import org.example.statement.SetStatement;
import org.example.statement.Statement;
import org.example.statement.VarAssignStatement;
import org.example.core.Environment;
import org.example.core.NativeFunction;
import org.example.expression.NumberExpression;
import org.example.expression.StringExpression;
import java.util.List;
import java.util.Scanner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;


public class MiniInterpreter {


    // ÚJ PARAMÉTER: compilerEnv
    public void interpret(String sourceCode, Environment environment, TypeEnvironment compilerEnv) {
        try {
            Parser parser = new Parser();
            List<Statement> statements = parser.parse(sourceCode);


            for (Statement statement : statements) {
                statement.typeCheck(compilerEnv);
            }

            for (Statement statement : statements) {
                statement.execute(environment);
            }
        } catch (Exception e) {
            System.err.println("Hiba történt: " + e.getMessage());
        }
    }

    public static void main(String[] args) {


        // A környezet inicializálása
        Environment globalEnv = new Environment();
        TypeEnvironment globalTypeEnv = new TypeEnvironment();
        MiniInterpreter interpreter = new MiniInterpreter();


        // 1. Aktuális idő lekérése (time)
        globalEnv.define("time", new NativeFunction() {
            @Override
            public Object call(List<Object> arguments) {
                return (double) System.currentTimeMillis();
            }
        });

        // 2. Matematikai funkció (sqrt)
        globalEnv.define("sqrt", new NativeFunction() {
            @Override
            public Object call(List<Object> arguments) {
                if (arguments.isEmpty() || !(arguments.get(0) instanceof Double)) {
                    throw new RuntimeException("A 'sqrt' fuggveny egy szamot var argumentumkent!");
                }
                return Math.sqrt((Double) arguments.get(0));
            }
        });

        // 3. Fájl olvasás (readfile)
        globalEnv.define("readfile", new NativeFunction() {
            @Override
            public Object call(List<Object> arguments) {
                if (arguments.isEmpty() || !(arguments.get(0) instanceof String)) {
                    throw new RuntimeException("A 'readfile' fuggveny egy szoveges utvonalat var!");
                }
                try {
                    return Files.readString(Paths.get((String) arguments.get(0)));
                } catch (IOException e) {
                    return "HIBA: A fajl nem olvashato: " + e.getMessage();
                }
            }
        });

        // 4. Felhasználói input (input)
        globalEnv.define("input", new NativeFunction() {
            @Override
            public Object call(List<Object> arguments) {
                if (arguments.isEmpty() || !(arguments.get(0) instanceof String)) {
                    throw new RuntimeException("A 'input' fuggveny egy szoveges promptot var!");
                }
                System.out.print(arguments.get(0)); 
                return new Scanner(System.in).nextLine();
            }
        });

        if (args.length > 0) {
            String filePath = args[0];
            try {
                String sourceCode = Files.readString(Paths.get(filePath));
                // Itt is 3 paraméter:
                interpreter.interpret(sourceCode, globalEnv, globalTypeEnv); 
            } catch (IOException e) {
                System.err.println("Hiba: " + e.getMessage());
            }
        } else {
            // Itt is 3 paraméter:
            startREPL(interpreter, globalEnv, globalTypeEnv);
        }
    }

    private static void startREPL(MiniInterpreter interpreter, Environment env, TypeEnvironment compilerEnv) {

        Scanner scanner = new Scanner(System.in);
        System.out.println("--- Mini REPL indult. Kilepes: 'exit()' ---");

        StringBuilder codeBuffer = new StringBuilder();
        int braceCount = 0;

        while (true) {
            // 1. Dinamikus prompt
            if (braceCount == 0) {
                System.out.print("mini> ");
            } else {
                System.out.print("....> "); 
            }

            String line = scanner.nextLine();
            
            // Ha épp nincs nyitott blokk, és kilépést kér
            if (line.trim().equals("exit()") && braceCount == 0) break;
            
            // Ha üres sort nyomtak a főmenüben, átugorja
            if (line.trim().isEmpty() && braceCount == 0) continue;

            // 2. Hozzáadja a sort a pufferhez egy sortöréssel
            codeBuffer.append(line).append("\n");
            
            // 3. Számolja a nyitó és csukó zárójeleket a beírt sorban
            braceCount += line.length() - line.replace("{", "").length();
            braceCount -= line.length() - line.replace("}", "").length();

            // 4. Ha minden megnyitott blokk lezárult
            if (braceCount <= 0) {

                interpreter.interpret(codeBuffer.toString(), env, compilerEnv);
                
                // 5. Puffer és számláló nullázása
                codeBuffer.setLength(0);
                braceCount = 0;
            }
        }
    }
}