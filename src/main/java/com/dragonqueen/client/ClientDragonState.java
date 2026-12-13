package com.dragonqueen.client;

/** État du dragon personnel affiché au HUD (envoyé par le serveur). maxHp = 0 : pas de dragon. */
public final class ClientDragonState {
    public static float hp, maxHp, stamina, maxStamina;
    public static boolean mounted;

    private ClientDragonState() {}

    public static void reset() {
        hp = maxHp = stamina = maxStamina = 0f;
        mounted = false;
    }
}
