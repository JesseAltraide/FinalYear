package com.example.finalyearproject.Enum;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Level {

    LEVEL_100 (100),
    LEVEL_200 (200),
    LEVEL_300 (300),
    LEVEL_400 (400),
    LEVEL_500 (500);


    private int value;
    Level(int value) {
        this.value = value;
    }

    @JsonValue
    public int getValue() {
        return value;
    }

    @JsonCreator
    public static Level fromValue(int value) {
        for (Level level : Level.values()) {
            if (level.value == value) {
                return level;
            }
        }
        throw new IllegalArgumentException("Invalid level value: " + value);
    }

    //Have to pass it as LEVEL_100 and so on

}
