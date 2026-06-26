package org.example.statement;

import org.example.core.Environment;
import org.example.core.MiniClass;
import org.example.core.TypeEnvironment;

import java.util.Map;


public class ClassStatement implements Statement {
    private String className;
    private Map<String, FunctionStatement> methods;

    public ClassStatement(String className, Map<String, FunctionStatement> methods) {
        this.className = className;
        this.methods = methods;
    }

    @Override
    public void execute(Environment env) {
        // Létrehozzuk a sablont a metódusokkal együtt, és elmentjük
        MiniClass miniClass = new MiniClass(className, methods);
        env.setVariable(className, miniClass);
    }

    @Override
    public void typeCheck(TypeEnvironment typeEnv) {
    }
}