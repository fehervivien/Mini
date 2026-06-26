package org.example.expression;

import org.example.core.Environment;
import org.example.core.MiniInstance;
import org.example.core.MiniType;
import org.example.core.TypeEnvironment;
import org.example.exception.MiniException;

// Ez az osztály képvisel egy "get" műveletet, amikor egy 
// objektum mezőjét szeretnénk lekérdezni (pl. obj.nev)

public class GetExpression implements Expression {
    private String objectName;
    private String propertyName;

    public GetExpression(String objectName, String propertyName) {
        this.objectName = objectName;
        this.propertyName = propertyName;
    }

    @Override
    public Object evaluate(Environment env) {
        Object obj = env.getVariable(objectName);
        
        if (obj instanceof MiniInstance) {
            // Lekéri az értéket az objektum belső Map-jéből
            return ((MiniInstance) obj).get(propertyName);
        }
        
        throw new MiniException("Hiba: '" + objectName + "' nem egy objektum!");
    }

    @Override
    public MiniType typeCheck(TypeEnvironment typeEnv) {
        return MiniType.UNKNOWN; 
    }
}