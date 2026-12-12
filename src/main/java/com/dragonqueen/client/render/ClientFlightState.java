package com.dragonqueen.client.render;

import java.util.HashSet;
import java.util.Set;

/** Joueurs Dragon actuellement en l'air (par numéro d'entité) : ailes plus amples en vol. */
public final class ClientFlightState {
    private static final Set<Integer> AIRBORNE = new HashSet<>();

    private ClientFlightState() {}

    public static void set(int entityId, boolean airborne) {
        if (airborne) AIRBORNE.add(entityId); else AIRBORNE.remove(entityId);
    }

    public static boolean isAirborne(int entityId) {
        return AIRBORNE.contains(entityId);
    }
}
