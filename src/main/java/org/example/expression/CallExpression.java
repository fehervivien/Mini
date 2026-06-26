package org.example.expression;

import org.example.statement.FunctionStatement;
import org.example.statement.Statement;
import org.example.core.Environment;
import org.example.core.MiniType;
import org.example.core.TypeEnvironment;
import org.example.exception.MiniException;
import org.example.exception.ReturnException;
import java.util.List;

/**
 * A CallExpression (Függvényhívás) osztály felelős egy már definiált függvény
 * futásidejű végrehajtásáért és az eredményének lekéréséért.
 * Kezeli a beépített standard függvényeket (pl. random, round),
 * a felhasználó által létrehozott (func) függvényeket.
 * Ez az osztály végzi a paraméterek átadását és a
 * lokális hatókör (Scope) felépítését is.
 */

public class CallExpression implements Expression {

    private String functionName;
    private List<Expression> arguments;


    public CallExpression(String functionName, List<Expression> arguments) {
        this.functionName = functionName;
        this.arguments = arguments;
    }


    @Override
    public Object evaluate(Environment env) {

        // 1. Kersee meg a függvényt az Environment-ben
        Object funcObj = env.getVariable(functionName);

        // 2. Ha natív függvény: (pl. a 'time')
        if (funcObj instanceof org.example.core.NativeFunction) {
            List<Object> evaluatedArgs = new java.util.ArrayList<>();
            for (Expression arg : arguments) {
             evaluatedArgs.add(arg.evaluate(env));
            }
            return ((org.example.core.NativeFunction) funcObj).call(evaluatedArgs);
        }

        // 3. Ha régi, kézi beépített függvény (random, round, length)
        if (functionName.equals("random")) return Math.random();
    
        Object firstArg = arguments.isEmpty() ? null : arguments.get(0).evaluate(env);
        if (functionName.equals("round")) return (double) Math.round((Double) firstArg);
        if (functionName.equals("length")) return (double) ((String) firstArg).length();

        // 4. Ha felhasználói függvény
        if (!(funcObj instanceof FunctionStatement)) {
            throw new MiniException("'" + functionName + "' nem egy fuggveny!");
        }

        FunctionStatement func = (FunctionStatement) funcObj;
        
        // Paraméterszám vizsgálat
        if (func.getParameters().size() != arguments.size()) {
            throw new MiniException("Hiba: a '" + functionName + "' fuggveny " + 
            func.getParameters().size() + " argumentumot var!");
        }

        Environment localEnv = new Environment(env);
        for (int i = 0; i < arguments.size(); i++) {
            localEnv.setVariable(func.getParameters().get(i), arguments.get(i).evaluate(env));
        }

        try {
            for (Statement stmt : func.getBody()) {
                stmt.execute(localEnv);
            }
        } catch (ReturnException e) {
            return e.getValue();
        }

        // Hamis érték
        return 0.0;
    }

    @Override
    public MiniType typeCheck(TypeEnvironment typeEnv) {
        return MiniType.UNKNOWN; 
    }
}