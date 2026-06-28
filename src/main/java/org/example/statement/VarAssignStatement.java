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
        }

        if (existingType != null) {
                        
            if (existingType == org.example.core.MiniType.NULL && exprType != org.example.core.MiniType.NULL) {
                typeEnv.define(varName, exprType); 
            }

            if (expression instanceof org.example.expression.NewExpression) {
                String objClass = ((org.example.expression.NewExpression) expression).getClassName();
                typeEnv.defineObjectVariable(varName, objClass);
            }
            
            else if (existingType != org.example.core.MiniType.NULL && exprType == org.example.core.MiniType.NULL) {
                throw new RuntimeException("Null-Safety Hiba: A(z) '" + varName + 
                    "' egy garantaltan " + existingType + 
                    " tipusu valtozo, nem ronthatod el 'null' ertekkel!");
            }
            
            else if (existingType != exprType && exprType != org.example.core.MiniType.UNKNOWN) {
                throw new RuntimeException("Szemantikai hiba: A(z) '" + varName + 
                    "' valtozo tipusa " + existingType + 
                    ", nem adhatsz neki " + exprType + " erteket!");
            }

        } else {
            typeEnv.define(varName, exprType);
        }
    }
}