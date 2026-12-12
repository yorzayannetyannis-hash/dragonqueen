package com.dragonqueen.data;

/**
 * Données persistantes d'un joueur. Sérialisées en JSON (Gson).
 * Toujours incrémenter SCHEMA_VERSION quand on ajoute des champs, et valider
 * dans PlayerDataStore.validate(). Les champs absents d'un ancien fichier
 * prennent la valeur par défaut ci-dessous.
 */
public class PlayerData {
    public static final int SCHEMA_VERSION = 3;

    public int schemaVersion = SCHEMA_VERSION;
    /** Id numérique de l'origine (voir Origin). */
    public int origin = Origin.NONE.id();

    // --- Progression draconique (utilisée seulement si origin == DRAGON) ---
    /** 0 = aucun (non-Dragon), 1..5 = stades. */
    public int stage = 0;
    public int level = 1;
    /** XP dans le niveau courant. */
    public int xp = 0;
    public int skillPoints = 0;
    /** Énergie draconique actuelle. */
    public float energy = 0f;
    /** Niveaux de compétences achetées : id -> niveau (voir skills.Skills). */
    public java.util.Map<String, Integer> skills = new java.util.HashMap<>();

    public Origin origin() {
        return Origin.fromId(origin);
    }

    public void setOrigin(Origin o) {
        this.origin = o.id();
    }

    public boolean isDragon() {
        return origin() == Origin.DRAGON;
    }
}
