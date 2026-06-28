package org.example.core;



//A Mini nyelv által felismert típusok fordítási időben.


public enum MiniType {
    NUMBER,    // Valós vagy egész számok
    STRING,    // Szöveges adatok
    BOOLEAN,   // Logikai igaz/hamis
    OBJECT,    // Osztálypéldányok
    VOID,      // Nincs visszatérési érték (pl. metódusok, amik csak csinálnak valamit)
    UNKNOWN,    // Olyan típus, amit fordítási időben (még) nem tudtunk kikövetkeztetni
    NULL,
    ARRAY
}