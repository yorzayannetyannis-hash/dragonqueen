package com.dragonqueen.client.render;

import java.util.HashMap;
import java.util.Map;

/** Dernier pouvoir lancé par chaque joueur (par numéro d'entité), pour l'animation de lancement. */
public final class ClientCastState {
    public static final long DURATION_MS = 650;
    private record Cast(int powerId, long startMs) {}
    private static final Map<Integer, Cast> CASTS = new HashMap<>();

    private ClientCastState() {}

    public static void start(int entityId, int powerId) {
        CASTS.put(entityId, new Cast(powerId, System.currentTimeMillis()));
    }

    /** Pouvoir en cours d'animation pour cette entité, ou 0. */
    public static int powerOf(int entityId) {
        Cast c = CASTS.get(entityId);
        if (c == null) return 0;
        if (System.currentTimeMillis() - c.startMs > DURATION_MS) {
            CASTS.remove(entityId);
            return 0;
        }
        return c.powerId;
    }

    /** Progression 0..1 de l'animation. */
    public static float progress(int entityId) {
        Cast c = CASTS.get(entityId);
        if (c == null) return 1f;
        return Math.min(1f, (System.currentTimeMillis() - c.startMs) / (float) DURATION_MS);
    }

    public static void reset() {
        CASTS.clear();
    }
}
