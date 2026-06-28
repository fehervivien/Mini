package org.example.expression;

import org.example.core.Environment;
import org.example.core.TypeEnvironment;
import org.example.core.MiniType;


public class NullExpression implements Expression {
    
    @Override
    public Object evaluate(Environment env) {
        return null;
    }

    @Override
    public MiniType typeCheck(TypeEnvironment typeEnv) {
        return MiniType.NULL;
    }
}