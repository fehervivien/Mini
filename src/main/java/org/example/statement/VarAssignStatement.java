package org.example.statement;

import org.example.core.Environment;
import org.example.core.TypeEnvironment;
import org.example.expression.Expression;

/*
 * A VarAssignStatement (Változó Értékadás utasítás)
 * felelős a változók létrehozásáért és a meglévő változók
 * értékének módosításáért.
 * Ez az utasítás végzi el a nyelvben az Állapotmódosítást
 * (State Mutation). Ez köti össze a Kifejezések (Expression)
 * által kiszámolt tiszta értékeket a program memóriájával
 * (Environment).
 */


public class VarAssignStatement implements Statement {

    private String varName;
    private Expression expression;



    public VarAssignStatement(String varName, Expression expression) {
        this.varName = varName;
        this.expression = expression;
    }


    @Override
    public void execute(Environment env) {
        // 1. A Jobbérték (RHS) kiértékelése
        Object value = expression.evaluate(env);

        // 2. A kiszámolt értéket eltárolja a környezetben.
        env.setVariable(varName, value);
    }


    @Override
    public void typeCheck(TypeEnvironment typeEnv) {

        org.example.core.MiniType exprType = expression.typeCheck(typeEnv);

        org.example.core.MiniType existingType = null;
        
        try {
            existingType = typeEnv.get(varName);
        } catch (RuntimeException e) {
            // Ha ide futunk be, az azt jelenti, hogy a változó még NEM létezik.
            // (A get() metódus dobott hibát, amit itt szépen elnyelünk)
        }

        if (existingType != null) {

            if (existingType != exprType && exprType != org.example.core.MiniType.UNKNOWN) {
                throw new RuntimeException("Szemantikai hiba: A(z) '" + varName + 
                    "' valtozo tipusa " + existingType + 
                    ", nem adhatsz neki " + exprType + " erteket!");
            }

        } else {
            typeEnv.define(varName, exprType);
        }
    }
}