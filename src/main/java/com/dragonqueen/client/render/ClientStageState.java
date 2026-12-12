package com.dragonqueen.client.render;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Stade de chaque Dragon en ligne (envoyé par le serveur), utilisé uniquement pour l'affichage. */
public final class ClientStageState {
    private static volatile Map<UUID, Integer> stages = new HashMap<>();

    private ClientStageState() {}

    public static void set(Map<UUID, Integer> m) {
        stages = new HashMap<>(m);
    }

    public static int get(UUID id) {
        return stages.getOrDefault(id, 0);
    }

    public static void reset() {
        stages = new HashMap<>();
    }
}
