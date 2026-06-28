package org.example.expression;

import org.example.core.Environment;
import org.example.core.TypeEnvironment;
import org.example.core.MiniType;
import java.util.ArrayList;
import java.util.List;



public class ArrayExpression implements Expression {
    
    private List<Expression> elements;

    public ArrayExpression(List<Expression> elements) {
        this.elements = elements;
    }

    @Override
    public Object evaluate(Environment env) {

        List<Object> arrayValues = new ArrayList<>();
        for (Expression expr : elements) {
            arrayValues.add(expr.evaluate(env));
        }
        return arrayValues;
    }

    @Override
    public MiniType typeCheck(TypeEnvironment typeEnv) {

        for (Expression expr : elements) {
            expr.typeCheck(typeEnv);
        }
        
        return MiniType.ARRAY;
    }
}