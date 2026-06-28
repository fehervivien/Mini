package org.example.statement;

import org.example.core.Environment;
import org.example.core.TypeEnvironment;
import org.example.core.MiniType;
import org.example.expression.Expression;
import java.util.List;



public class IndexAssignStatement implements Statement {
    private String arrayName;
    private Expression indexExpr;
    private Expression valueExpr;

    public IndexAssignStatement(String arrayName, Expression indexExpr, Expression valueExpr) {
        this.arrayName = arrayName;
        this.indexExpr = indexExpr;
        this.valueExpr = valueExpr;
    }

    @Override
    public void execute(Environment env) {
        // 1. Lekéri a listát, az indexet és az új értéket
        Object arrayObj = env.getVariable(arrayName);
        Object indexObj = indexExpr.evaluate(env);
        Object valueObj = valueExpr.evaluate(env);

        // 2. Biztonsági ellenőrzések futásidőben
        if (!(arrayObj instanceof List)) {
            throw new RuntimeException("Futasideju hiba: A(z) '" + arrayName + "' nem egy tomb!");
        }
        if (!(indexObj instanceof Double)) {
            throw new RuntimeException("Futasideju hiba: A tomb indexe csak szam lehet!");
        }

        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) arrayObj;
        int index = ((Double) indexObj).intValue();

        if (index < 0 || index >= list.size()) {
            throw new RuntimeException("Futasideju hiba: Nincs ilyen elem a tombben! Kert index: " + index);
        }

        // 3. Az elem felülírása a Java beépített set() metódusával
        list.set(index, valueObj);
    }

    @Override
    public void typeCheck(TypeEnvironment typeEnv) {
        // 1. Létezik a tömb a fordító memóriájában, és tényleg tömb?
        MiniType arrayType = typeEnv.get(arrayName);
        if (arrayType != MiniType.ARRAY && arrayType != MiniType.UNKNOWN) {
            throw new RuntimeException("Szemantikai hiba: A(z) '" + arrayName + "' nem ARRAY, hanem " + arrayType);
        }

        // 2. Helyes típusú az index?
        MiniType indexType = indexExpr.typeCheck(typeEnv);
        if (indexType != MiniType.NUMBER && indexType != MiniType.UNKNOWN) {
            throw new RuntimeException("Szemantikai hiba: Az index csak NUMBER lehet, de ezt kaptam: " + indexType);
        }

        // 3. Lefuttatja a jobb oldal (pl. matematikai művelet) ellenőrzését is
        valueExpr.typeCheck(typeEnv);
    }
}