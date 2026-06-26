package org.example.core;

import org.example.exception.MiniException;
import org.example.statement.FunctionStatement;
import java.util.HashMap;
import java.util.Map;



public class MiniInstance {
    private MiniClass miniClass;
    private Map<String, Object> fields = new HashMap<>();

    // Most már magát az osztályt (sablont) kapja meg, nem csak a nevet
    public MiniInstance(MiniClass miniClass) {
        this.miniClass = miniClass;
    }

    public Object get(String name) {
        // 1. Először megnézzük a saját változóit (mezőit)
        if (fields.containsKey(name)) {
            return fields.get(name);
        }
        
        // 2. ÚJ: Ha nincs ilyen mező, megkérdezi a sablont, hogy van-e ilyen metódus!
        FunctionStatement method = miniClass.getMethod(name);
        if (method != null) {
            return method;
        }

        throw new MiniException("A(z) '" + miniClass.getName() + "' peldanynak nincs '" + name + "' mezoje vagy metodusa.");
    }

    public void set(String name, Object value) {
        fields.put(name, value);
    }

    @Override
    public String toString() {
        return miniClass.getName() + " peldany";
    }
}