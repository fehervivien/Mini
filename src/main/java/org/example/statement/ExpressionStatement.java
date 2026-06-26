package org.example.statement;

import org.example.core.Environment;
import org.example.core.TypeEnvironment;
import org.example.expression.Expression;


public class ExpressionStatement implements Statement {

    private Expression expression;

    public ExpressionStatement(Expression expression) {
        this.expression = expression;
    }

    @Override
    public void execute(Environment env) {
        expression.evaluate(env);
    }

    @Override
    public void typeCheck(TypeEnvironment typeEnv) {
    }
}