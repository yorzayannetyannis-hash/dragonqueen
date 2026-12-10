package com.dragonqueen.client;

/** Copie client de la progression, affichage uniquement. Le serveur est la source de vérité. */
public final class ClientProgressState {
    public static int stage, level, xp, xpNeeded = 100, skillPoints;
    public static float energy, maxEnergy;

    private ClientProgressState() {}

    public static void reset() {
        stage = 0; level = 1; xp = 0; xpNeeded = 100; skillPoints = 0; energy = 0; maxEnergy = 0;
    }
}
