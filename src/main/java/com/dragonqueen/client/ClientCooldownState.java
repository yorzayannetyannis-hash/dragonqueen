package com.dragonqueen.client;

import java.util.HashMap;
import java.util.Map;

/** Fin du temps de recharge de chaque pouvoir (données du serveur, pour l'affichage du HUD). */
public final class ClientCooldownState {
    private static final Map<Integer, Long> END = new HashMap<>();

    private ClientCooldownState() {}

    public static void start(int powerId, int ms) {
        END.put(powerId, System.currentTimeMillis() + ms);
    }

    /** Millisecondes restantes (0 si prêt). */
    public static long remaining(int powerId) {
        Long e = END.get(powerId);
        if (e == null) return 0;
        return Math.max(0, e - System.currentTimeMillis());
    }

    public static void reset() {
        END.clear();
    }
}
