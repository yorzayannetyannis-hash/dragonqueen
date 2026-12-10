package com.dragonqueen.client;

import com.dragonqueen.data.Origin;

/** Copie côté client de l'origine, uniquement pour l'affichage. Le serveur reste la source de vérité. */
public final class ClientOriginState {
    private static Origin origin = Origin.NONE;

    private ClientOriginState() {}

    public static Origin get() {
        return origin;
    }

    public static void set(Origin o) {
        origin = o;
    }
}
