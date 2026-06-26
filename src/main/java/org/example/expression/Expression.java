package org.example.expression;

import org.example.core.Environment;
import org.example.core.MiniType;
import org.example.core.TypeEnvironment;

/*
 * Az Expression interfész egy közös szabálygyűjtemény,
 * ami garantálja, hogy a szintaxisfa minden eleme
 * (számok, szövegek, műveletek) ugyanúgy működjön:
 * mindegyiktől meg lehessen kérdezni az értékét
 * az evaluate() függvénnyel.
 */
public interface Expression {

    Object evaluate(Environment env);

    // A fordításidejű típus-ellenőrzés és kikövetkeztetés
    MiniType typeCheck(TypeEnvironment typeEnv);
}