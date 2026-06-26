package org.example.core;

import java.util.HashMap;
import java.util.Map;



public class TypeEnvironment {
    private Map<String, MiniType> variableTypes = new HashMap<>();
    private TypeEnvironment parent;

    public TypeEnvironment() { 
        this.parent = null; 
    }
    
    public TypeEnvironment(TypeEnvironment parent) { 
        this.parent = parent; 
    }

    public void define(String name, MiniType type) {
        variableTypes.put(name, type);
    }

    public MiniType get(String name) {
        if (variableTypes.containsKey(name)) {
            return variableTypes.get(name);
        }
        if (parent != null) {
            return parent.get(name);
        }
        throw new RuntimeException("Szemantikai hiba (Forditas elott): Ismeretlen valtozo: '" + name + "'");
    }
}