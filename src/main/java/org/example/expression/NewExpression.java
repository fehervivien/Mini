package org.example.expression;

import org.example.core.Environment;
import org.example.core.MiniClass;
import org.example.core.MiniInstance;
import org.example.core.MiniType;
import org.example.core.TypeEnvironment;
import org.example.exception.MiniException;

// Ez az osztály képvisel egy "new" műveletet, amikor egy 
// új objektumot szeretnénk létrehozni egy osztály alapján 
// (pl. new Ember())


public class NewExpression implements Expression {
    private String className;

    public NewExpression(String className) {
        this.className = className;
    }

    public String getClassName() {
        return className;
    }

    @Override
    public Object evaluate(Environment env) {
        Object classObj = env.getVariable(className);
        
        if (!(classObj instanceof MiniClass)) {
            throw new MiniException("Hiba: '" + className + "' nem egy osztaly, igy nem peldanyosithato!");
        }
        
        return new MiniInstance((MiniClass) classObj);
    }

    @Override
    public org.example.core.MiniType typeCheck(org.example.core.TypeEnvironment typeEnv) {
        
        if (!typeEnv.isClassDefined(className)) {
            throw new RuntimeException("Szemantikai hiba: Ismeretlen osztaly: '" + className + "'. Nem peldanyosithato!");
        }
        
        return org.example.core.MiniType.OBJECT;
    }
}