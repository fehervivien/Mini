package org.example.statement;

import org.example.core.Environment;
import org.example.core.MiniInstance;
import org.example.core.TypeEnvironment;
import org.example.expression.Expression;
import org.example.exception.MiniException;

// Ez az osztály képvisel egy "set" műveletet, amikor egy 
// objektum mezőjét szeretnénk beállítani (pl. obj.nev = "piros")

public class SetStatement implements Statement {
    private String objectName;
    private String propertyName;
    private Expression value;

    public SetStatement(String objectName, String propertyName, Expression value) {
        this.objectName = objectName;
        this.propertyName = propertyName;
        this.value = value;
    }

    @Override
    public void execute(Environment env) {
        Object obj = env.getVariable(objectName);
        
        if (obj instanceof MiniInstance) {
            // Kiértékeli a jobb oldalt (pl. "piros")
            // és beállítja a mezőt
            Object evalValue = value.evaluate(env);
            ((MiniInstance) obj).set(propertyName, evalValue);
        } else {
            throw new MiniException("Hiba: '" + objectName + "' nem egy objektum, nem lehet mezot beallitani!");
        }
    }

    @Override
    public void typeCheck(TypeEnvironment typeEnv) {
        // Egyelőre csak a jobb oldali értéket (value) ellenőrizzük le.
        // Az objektumok mezőinek szigorú típus-ellenőrzése a 2. fázis része lesz!
        value.typeCheck(typeEnv);
    }

}