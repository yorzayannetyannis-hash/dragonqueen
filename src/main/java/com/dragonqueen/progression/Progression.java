package com.dragonqueen.progression;

import com.dragonqueen.data.Origin;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.skills.Skills;

import java.util.HashMap;

/**
 * Règles de progression, 100 % côté serveur. Aucune méthode ici ne touche au réseau
 * ni au disque : l'appelant sauvegarde et synchronise.
 *
 * Seul un Dragon de naissance progresse. Humain et "aucune origine" restent à stade 0.
 */
public final class Progression {
    private Progression() {}

    public static final int MAX_LEVEL = 100;
    public static final int MAX_STAGE = 5;
    /** Niveau minimum pour atteindre chaque stade (index = stade). */
    private static final int[] STAGE_MIN_LEVEL = {0, 1, 10, 25, 45, 70};
    private static final int MAX_XP_PER_CALL = 1_000_000;
    /** Points offerts à un nouveau Dragon pour qu'il puisse tout de suite essayer l'arbre. */
    public static final int STARTER_SKILL_POINTS = 5;

    public static final String[] STAGE_NAMES = {
            "Aucun", "Jeune Dragon", "Dragon éveillé", "Dragon évolué", "Héritière des Dragons", "Reine des Dragons"
    };

    public static String stageName(int stage) {
        return STAGE_NAMES[Math.max(0, Math.min(MAX_STAGE, stage))];
    }

    public static int xpForNext(int level) {
        return 100 + (level - 1) * 40;
    }

    /** Énergie max de base selon le stade (sans compétences). */
    public static int maxEnergy(int stage) {
        return stage <= 0 ? 0 : 100 + 50 * (stage - 1);
    }

    /** Régénération de base par seconde selon le stade (sans compétences). */
    public static float regenPerSecond(int stage) {
        return stage <= 0 ? 0f : 2f + stage;
    }

    /** Énergie max réelle du joueur : base du stade + compétence « Réserve draconique » (+10 %/niveau). */
    public static float maxEnergy(PlayerData d) {
        return maxEnergy(d.stage) * (1f + 0.10f * Skills.level(d, "energy_pool"));
    }

    /** Régénération réelle : base du stade + compétence « Flux draconique » (+10 %/niveau). */
    public static float regenPerSecond(PlayerData d) {
        return regenPerSecond(d.stage) * (1f + 0.10f * Skills.level(d, "energy_regen"));
    }

    /** À appeler après tout changement d'origine : initialise ou efface la progression. */
    public static void onOriginChanged(PlayerData d) {
        d.infection = 0;
        d.infectionXp = 0;
        d.bladeGiven = false;
        d.bladeSheathed = false;
        d.skills = new HashMap<>();
        d.level = 1;
        d.xp = 0;
        d.skillPoints = 0;
        if (d.isDragon()) {
            d.stage = 1;
            d.skillPoints = STARTER_SKILL_POINTS;
            d.energy = maxEnergy(d);
        } else {
            d.stage = 0;
            d.energy = 0f;
        }
    }

    public record Result(int levelsGained, int stagesGained) {
        public static final Result NONE = new Result(0, 0);
    }

    /** Ajoute de l'XP à un Dragon de naissance. Humains : aucun effet. */
    public static Result addXp(PlayerData d, long amount) {
        if (!d.isDragon() || amount <= 0) return Result.NONE;
        long add = Math.min(amount, MAX_XP_PER_CALL);
        long xp = d.xp + add;
        int levels = 0;
        while (d.level < MAX_LEVEL && xp >= xpForNext(d.level)) {
            xp -= xpForNext(d.level);
            d.level++;
            d.skillPoints++;
            levels++;
        }
        d.xp = d.level >= MAX_LEVEL ? 0 : (int) Math.min(xp, xpForNext(d.level) - 1L);
        int stages = autoEvolve(d);
        return new Result(levels, stages);
    }

    /** Évolution naturelle : monte de stade tant que le niveau requis est atteint. */
    public static int autoEvolve(PlayerData d) {
        if (!d.isDragon()) return 0;
        int gained = 0;
        while (d.stage < MAX_STAGE && d.level >= STAGE_MIN_LEVEL[d.stage + 1]) {
            d.stage++;
            d.skillPoints += 2;
            gained++;
        }
        clampEnergy(d);
        return gained;
    }

    /** Évolution administrateur : ignore les conditions. Retourne false si non-Dragon. */
    public static boolean forceStage(PlayerData d, int stage) {
        if (!d.isDragon() || stage < 1 || stage > MAX_STAGE) return false;
        d.stage = stage;
        // Un stade forcé donne aussi le niveau minimal et les points correspondants
        // (sinon l'arbre reste verrouillé : niveau trop bas, 0 point).
        if (d.level < STAGE_MIN_LEVEL[stage]) d.level = STAGE_MIN_LEVEL[stage];
        grantMissingPoints(d);
        d.energy = maxEnergy(d);
        return true;
    }

    /** Points qu'un Dragon de ce niveau et de ce stade devrait avoir gagnés au total. */
    public static int expectedTotalPoints(PlayerData d) {
        return STARTER_SKILL_POINTS + (d.level - 1) + 2 * (d.stage - 1);
    }

    /** Complète les points manquants (stade/niveau forcés par commande ou anciennes sauvegardes). */
    public static void grantMissingPoints(PlayerData d) {
        if (!d.isDragon()) return;
        int missing = expectedTotalPoints(d) - Skills.spentPoints(d) - d.skillPoints;
        if (missing > 0) d.skillPoints += missing;
    }

    public static boolean setLevel(PlayerData d, int level) {
        if (!d.isDragon()) return false;
        d.level = Math.max(1, Math.min(MAX_LEVEL, level));
        d.xp = 0;
        grantMissingPoints(d);
        return true;
    }

    public static boolean addSkillPoints(PlayerData d, int amount) {
        if (!d.isDragon()) return false;
        d.skillPoints = (int) Math.max(0, Math.min(1_000_000L, (long) d.skillPoints + amount));
        return true;
    }

    public static boolean setXp(PlayerData d, int xp) {
        if (!d.isDragon()) return false;
        d.xp = 0;
        return addXp(d, Math.max(0, xp)) != null;
    }

    public static void clampEnergy(PlayerData d) {
        float max = maxEnergy(d);
        if (d.energy > max) d.energy = max;
        if (d.energy < 0f) d.energy = 0f;
    }

    /** Pour les pouvoirs à venir : retire de l'énergie si assez disponible. */
    public static boolean tryConsumeEnergy(PlayerData d, float cost) {
        if (!d.isDragon() || d.energy < cost) return false;
        d.energy -= cost;
        return true;
    }

    /** Régénération pour `seconds` secondes. Retourne true si la valeur a changé. */
    public static boolean regen(PlayerData d, float seconds) {
        if (!d.isDragon()) return false;
        float before = d.energy;
        d.energy += regenPerSecond(d) * seconds;
        clampEnergy(d);
        return d.energy != before;
    }

    // --- Infection (logique pure, testable) ---------------------------------------------------
    public static final int MAX_INFECTION = 4;
    /** XP d'infection requise pour chaque stade (index = stade). */
    private static final int[] INFECTION_XP = {0, 0, 100, 300, 700};

    public static int infectionStageFor(int xp) {
        int stage = 1;
        for (int s = 2; s <= MAX_INFECTION; s++) if (xp >= INFECTION_XP[s]) stage = s;
        return stage;
    }

    /** Infecte un humain sain. Faux pour un Dragon, une origine absente ou un humain déjà infecté. */
    public static boolean infect(PlayerData d) {
        if (d.origin() != Origin.HUMAN || d.infection != 0) return false;
        d.infection = 1;
        d.infectionXp = 0;
        return true;
    }

    public static boolean removeInfection(PlayerData d) {
        if (d.infection == 0) return false;
        d.infection = 0;
        d.infectionXp = 0;
        return true;
    }

    /** Force un stade d'infection (admin) : l'XP est alignée sur le seuil du stade. */
    public static boolean setInfectionStage(PlayerData d, int stage) {
        if (d.origin() != Origin.HUMAN || stage < 1 || stage > MAX_INFECTION) return false;
        d.infection = stage;
        d.infectionXp = INFECTION_XP[stage];
        return true;
    }

    /** Ajoute de l'XP d'infection. Retourne true si le stade a augmenté. Jamais au-delà du stade 4. */
    public static boolean addInfectionXp(PlayerData d, int amount) {
        if (d.origin() != Origin.HUMAN || d.infection < 1 || amount <= 0) return false;
        d.infectionXp = (int) Math.min(INFECTION_XP[MAX_INFECTION] * 2L, (long) d.infectionXp + amount);
        int st = infectionStageFor(d.infectionXp);
        if (st > d.infection) {
            d.infection = st;
            return true;
        }
        return false;
    }

    /** Remet des valeurs sûres si le fichier est incohérent (appelé au chargement). */
    public static void sanitize(PlayerData d) {
        Skills.sanitize(d);
        // Seuls les humains peuvent être infectés ; jamais plus de 4 stades.
        if (d.origin() != Origin.HUMAN) {
            d.infection = 0;
            d.infectionXp = 0;
        } else {
            d.infection = Math.max(0, Math.min(MAX_INFECTION, d.infection));
            d.infectionXp = Math.max(0, d.infectionXp);
            if (d.infection > 0 && d.infectionXp < INFECTION_XP[d.infection]) d.infectionXp = INFECTION_XP[d.infection];
        }
        if (!d.isDragon()) {
            d.stage = 0;
            d.energy = 0f;
            d.level = 1;
            d.xp = 0;
            d.skillPoints = 0;
            return;
        }
        if (d.stage < 1) d.stage = 1;
        if (d.stage > MAX_STAGE) d.stage = MAX_STAGE;
        d.level = Math.max(1, Math.min(MAX_LEVEL, d.level));
        d.xp = Math.max(0, d.xp);
        if (d.level < MAX_LEVEL && d.xp >= xpForNext(d.level)) d.xp = xpForNext(d.level) - 1;
        d.skillPoints = Math.max(0, d.skillPoints);
        if (Float.isNaN(d.energy)) d.energy = 0f;
        clampEnergy(d);
    }
}
