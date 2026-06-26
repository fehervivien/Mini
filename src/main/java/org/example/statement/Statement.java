package org.example.statement;

import org.example.core.Environment;
import org.example.core.TypeEnvironment;

/*
 * A Statement (Utasítás/Parancs) interfész
 * a program állapotát (State) módosítják
 * mellékhatások (Side effects) révén.
 */
public interface Statement {
    
    void execute(Environment env);

    void typeCheck(TypeEnvironment typeEnv);
}
