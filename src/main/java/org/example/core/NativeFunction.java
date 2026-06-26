package org.example.core;

import java.util.List;

public interface NativeFunction {
    // A Mini nyelv argumentumokat ad át listában, 
    // és a függvény visszaad egy eredményt (pl. Double vagy String)
    Object call(List<Object> arguments);
}