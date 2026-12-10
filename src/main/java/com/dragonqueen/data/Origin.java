package com.dragonqueen.data;

import java.util.Locale;

/** Origine d'un joueur. L'id numérique est stable : ne jamais le réordonner. */
public enum Origin {
    NONE(0),
    HUMAN(1),
    DRAGON(2);

    private final int id;

    Origin(int id) {
        this.id = id;
    }

    public int id() {
        return id;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Origin fromId(int id) {
        for (Origin o : values()) {
            if (o.id == id) return o;
        }
        return NONE;
    }

    /** Origines qu'un joueur peut choisir lui-même. */
    public boolean isChoosable() {
        return this == HUMAN || this == DRAGON;
    }
}
