package org.example.core;

import org.example.statement.FunctionStatement;
import java.util.HashMap;
import java.util.Map;


public class MiniClass {
    private String name;
    // Itt tároljuk az osztályhoz tartozó metódusokat
    private Map<String, FunctionStatement> methods;

    public MiniClass(String name, Map<String, FunctionStatement> methods) {
        this.name = name;
        this.methods = methods;
    }

    public String getName() {
        return name;
    }

    // Visszaadja a metódust név alapján (ha létezik)
    public FunctionStatement getMethod(String name) {
        return methods.get(name);
    }

    @Override
    public String toString() {
        return "<class " + name + ">";
    }
}