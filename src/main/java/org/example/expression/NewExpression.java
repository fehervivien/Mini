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

    @Override
    public Object evaluate(Environment env) {
        Object classObj = env.getVariable(className);
        
        if (!(classObj instanceof MiniClass)) {
            throw new MiniException("Hiba: '" + className + "' nem egy osztaly, igy nem peldanyosithato!");
        }
        
        return new MiniInstance((MiniClass) classObj);
    }

    @Override
    public MiniType typeCheck(TypeEnvironment typeEnv) {
        return MiniType.UNKNOWN; 
    }
}