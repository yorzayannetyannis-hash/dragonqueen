package com.dragonqueen.abilities;

/** Table des pouvoirs (sans dépendance Minecraft) : partagée par le serveur, les touches et le HUD. */
public final class PowerInfo {
    private PowerInfo() {}

    public record Power(int id, String key, String name, float cost, int minStage, long cooldownMs) {}

    public static final Power[] ALL = {
            new Power(6, "R", "Griffes draconiques", 15f, 1, 1500),
            new Power(3, "C", "Souffle de l'End", 30f, 1, 4000),
            new Power(4, "Z", "Flammes draconiques", 20f, 2, 3000),
            new Power(1, "V", "Téléportation", 25f, 2, 2000),
            new Power(2, "X", "Sang de Dragon", 40f, 2, 300000),
            new Power(5, "B", "Rugissement royal", 45f, 3, 8000),
            new Power(7, "Y", "Explosion draconique", 60f, 3, 10000),
            new Power(8, "K", "Aura de la Reine", 50f, 4, 20000),
            new Power(9, "N", "Vague de la lame", 35f, 4, 2500),
            new Power(10, "M", "Lame chargée (maintenir)", 45f, 4, 6000),
            new Power(12, "U", "Ultime de la lame", 100f, 5, 40000),
            new Power(13, "L", "Dégainer / ranger la lame", 0f, 4, 1000),
            new Power(14, "J", "Dragon personnel", 30f, 3, 3000),
    };

    public static Power get(int id) {
        for (Power p : ALL) if (p.id() == id) return p;
        return null;
    }
}
