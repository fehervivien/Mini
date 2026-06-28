package org.example.core;

import java.util.HashMap;
import java.util.Map;



public class TypeEnvironment {
    
    private Map<String, MiniType> variableTypes = new HashMap<>();
    private TypeEnvironment parent;
    private java.util.Map<String, java.util.List<String>> classDefinitions = new java.util.HashMap<>();
    private java.util.Map<String, String> objectVariableClasses = new java.util.HashMap<>();


    // 1. Osztály regisztrálása a memóriába
    public void defineClass(String className, java.util.List<String> methods) {
        classDefinitions.put(className, methods);
    }

    // 2. Létezik-e ez az osztály?
    public boolean isClassDefined(String className) {
        if (classDefinitions.containsKey(className)) {
            return true;
        }
        if (parent != null) {
            return parent.isClassDefined(className);
        }
        return false;
    }

    // 3. Van-e ilyen metódusa az osztálynak?
    public boolean hasMethod(String className, String methodName) {
        if (classDefinitions.containsKey(className)) {
            return classDefinitions.get(className).contains(methodName);
        }
        if (parent != null) {
            return parent.hasMethod(className, methodName);
        }
        return false;
    }

    public void defineObjectVariable(String varName, String className) {
        objectVariableClasses.put(varName, className);
    }

    public String getObjectVariableClass(String varName) {
        if (objectVariableClasses.containsKey(varName)) {
            return objectVariableClasses.get(varName);
        }
        if (parent != null) {
            return parent.getObjectVariableClass(varName);
        }
        return null;
    }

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