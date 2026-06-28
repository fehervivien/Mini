package org.example.expression;

import org.example.core.Environment;
import org.example.core.TypeEnvironment;
import org.example.core.MiniType;

import java.util.List;

public class IndexExpression implements Expression {
    private Expression arrayExpr;
    private Expression indexExpr;

    public IndexExpression(Expression arrayExpr, Expression indexExpr) {
        this.arrayExpr = arrayExpr;
        this.indexExpr = indexExpr;
    }

    @Override
    public Object evaluate(Environment env) {
        // 1. Kiértékeli magát a listát és a kért indexet
        Object arrayObject = arrayExpr.evaluate(env);
        Object indexObject = indexExpr.evaluate(env);

        // 2. Futásidejű védelem
        if (!(arrayObject instanceof List)) {
            throw new RuntimeException("Futasideju hiba: Csak tomboket lehet indexelni!");
        }
        if (!(indexObject instanceof Double)) {
            throw new RuntimeException("Futasideju hiba: A tomb indexe csak szam lehet!");
        }

        List<?> list = (List<?>) arrayObject;
        int index = ((Double) indexObject).intValue();

        // 3. Túlcsordulás védelem (Index out of bounds)
        if (index < 0 || index >= list.size()) {
            throw new RuntimeException("Futasideju hiba: Nincs ilyen elem a tombben! Kert index: " + index + ", Tomb merete: " + list.size());
        }

        // 4. Elem visszaadása
        return list.get(index);
    }

    @Override
    public MiniType typeCheck(TypeEnvironment typeEnv) {

        MiniType arrayType = arrayExpr.typeCheck(typeEnv);
        MiniType indexType = indexExpr.typeCheck(typeEnv);

        if (arrayType != MiniType.ARRAY && arrayType != MiniType.UNKNOWN) {
            throw new RuntimeException("Szemantikai hiba: Csak ARRAY tipust lehet indexelni, de ezt kaptam: " + arrayType);
        }
        if (indexType != MiniType.NUMBER && indexType != MiniType.UNKNOWN) {
            throw new RuntimeException("Szemantikai hiba: A tomb indexe csak NUMBER lehet, de ezt kaptam: " + indexType);
        }

        return MiniType.UNKNOWN; 
    }
}