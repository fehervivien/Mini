package org.example.expression;

import org.example.core.Environment;
import org.example.core.MiniInstance;
import org.example.core.MiniType;
import org.example.core.TypeEnvironment;
import org.example.statement.FunctionStatement;
import org.example.statement.Statement;
import java.util.ArrayList;
import java.util.List;



public class MethodCallExpression implements Expression {
    private String objectName;
    private String methodName;
    private List<Expression> arguments;

    public MethodCallExpression(String objectName, String methodName, List<Expression> arguments) {
        this.objectName = objectName;
        this.methodName = methodName;
        this.arguments = arguments;
    }

    @Override
    public Object evaluate(Environment env) {
        Object obj = env.getVariable(objectName);
        if (!(obj instanceof MiniInstance)) {
            throw new RuntimeException("Hiba: '" + objectName + "' nem egy objektum!");
        }
        MiniInstance instance = (MiniInstance) obj;

        Object methodObj = instance.get(methodName);
        if (!(methodObj instanceof FunctionStatement)) {
            throw new RuntimeException("Hiba: '" + methodName + "' nem egy metodus!");
        }
        FunctionStatement method = (FunctionStatement) methodObj;

        List<Object> evalArgs = new ArrayList<>();
        for (Expression arg : arguments) {
            evalArgs.add(arg.evaluate(env));
        }

        Environment localEnv = new Environment(env);
        
        localEnv.setVariable("this", instance);

        List<String> params = method.getParameters();
        for (int i = 0; i < params.size(); i++) {
            if (i < evalArgs.size()) {
                localEnv.setVariable(params.get(i), evalArgs.get(i));
            }
        }

        for (Statement stmt : method.getBody()) {
            stmt.execute(localEnv);
        }
        
        return null;
    }

    @Override
    public org.example.core.MiniType typeCheck(org.example.core.TypeEnvironment typeEnv) {
        
        // 1. Lekérdezi a változó alap típusát
        org.example.core.MiniType varType = null;

        try {
            varType = typeEnv.get(objectName);
        } catch (RuntimeException e) {
            throw new RuntimeException("Szemantikai hiba: A(z) '" + objectName + "' valtozo nem letezik!");
        }

        // 2. Objektum-e egyáltalán?
        if (varType != org.example.core.MiniType.OBJECT) {
            throw new RuntimeException("Szemantikai hiba: A(z) '" + objectName + "' nem objektum, igy nincsenek metodusai!");
        }

        // 3. Lekérdezi a pontos osztálynevét a memóriából (pl. "Auto")
        String className = typeEnv.getObjectVariableClass(objectName);
        if (className == null) {
            return org.example.core.MiniType.UNKNOWN;
        }

        // 4. Benne van-e az osztálytervben ez a metódus?
        if (!typeEnv.hasMethod(className, methodName)) {
            throw new RuntimeException("Szemantikai hiba: A(z) '" + className + "' osztalynak nincs '" + methodName + "' nevu metodusa!");
        }

        return org.example.core.MiniType.UNKNOWN;
    }
}