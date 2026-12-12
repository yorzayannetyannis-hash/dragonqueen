package com.dragonqueen.skills;

import com.dragonqueen.data.PlayerData;
import com.dragonqueen.progression.Progression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Arbre de compétences des Dragons de naissance (6 branches). Code partagé client/serveur :
 * le client s'en sert pour l'affichage, le SERVEUR est seul à valider les achats.
 *
 * Règle d'honnêteté : une compétence n'est achetable (implemented = true) que si son effet
 * existe réellement dans le jeu. Les autres sont affichées « Bientôt disponible » et refusées
 * par le serveur ; elles seront activées quand le pouvoir correspondant sera codé.
 */
public final class Skills {
    private Skills() {}

    public enum Branch {
        PUISSANCE("Puissance draconique"),
        FLAMMES("Souffle et flammes"),
        MOBILITE("Mobilité et vol"),
        ROYAL("Pouvoir royal"),
        BLADE("Maîtrise Queen's Blade"),
        DRAGON("Dragon personnel");

        public final String label;

        Branch(String label) {
            this.label = label;
        }
    }

    public record Skill(String id, Branch branch, String name, String description, String effect,
                        int maxLevel, int baseCost, int requiredStage, int requiredLevel,
                        String prereq, int prereqLevel, boolean implemented) {
        /** Coût du prochain niveau, sachant que `current` niveaux sont déjà achetés. */
        public int costOfNext(int current) {
            return baseCost * (current + 1);
        }
    }

    private static final Map<String, Skill> ALL = new LinkedHashMap<>();

    private static void add(Branch b, String id, String name, String desc, String effect, int max, int base,
                            int stage, int level, String prereq, int prereqLevel, boolean impl) {
        ALL.put(id, new Skill(id, b, name, desc, effect, max, base, stage, level, prereq, prereqLevel, impl));
    }

    static {
        // --- Puissance draconique ---
        add(Branch.PUISSANCE, "claws", "Griffes acérées", "Renforce tes coups au corps à corps.", "+10 % de dégâts par niveau", 5, 1, 1, 1, null, 0, true);
        add(Branch.PUISSANCE, "magic", "Magie draconique", "Renforce tes pouvoirs.", "+10 % de dégâts des souffles et du rugissement par niveau", 5, 1, 2, 5, "claws", 1, true);
        add(Branch.PUISSANCE, "explosion", "Explosions", "Augmente la puissance des explosions.", "+10 % de zone par niveau", 5, 2, 3, 25, "magic", 2, true);
        add(Branch.PUISSANCE, "ultimate", "Attaque ultime", "Libère toute ta puissance.", "+15 % de dégâts par niveau", 3, 3, 4, 45, "explosion", 2, false);

        // --- Souffle et flammes ---
        add(Branch.FLAMMES, "end_breath", "Souffle de l'End", "Améliore le Souffle de l'End.", "+10 % de puissance par niveau", 5, 1, 1, 3, null, 0, true);
        add(Branch.FLAMMES, "flames", "Flammes draconiques", "Améliore les flammes.", "+10 % de dégâts de feu par niveau", 5, 1, 2, 10, "end_breath", 1, true);
        add(Branch.FLAMMES, "breath_range", "Portée du souffle", "Allonge la portée des souffles.", "+2 blocs par niveau", 3, 2, 2, 12, "flames", 1, true);
        add(Branch.FLAMMES, "breath_cost", "Économie d'énergie", "Réduit le coût des souffles.", "-8 % de coût par niveau", 3, 2, 3, 25, "end_breath", 2, true);

        // --- Mobilité et vol ---
        add(Branch.MOBILITE, "agility", "Agilité draconique", "Tu te déplaces plus vite.", "+6 % de vitesse par niveau", 5, 1, 1, 1, null, 0, true);
        add(Branch.MOBILITE, "accel", "Accélération", "Tu voles plus vite.", "+10 % de vitesse de vol par niveau", 3, 2, 2, 12, "agility", 1, true);
        add(Branch.MOBILITE, "stamina", "Endurance de vol", "Le vol consomme moins d'énergie.", "-10 % de coût de vol par niveau", 5, 1, 3, 25, "agility", 1, true);
        add(Branch.MOBILITE, "hover", "Vol stationnaire", "Reste immobile dans les airs.", "Sans elle, tu descends doucement quand tu ne bouges pas", 1, 3, 3, 30, "accel", 2, true);

        // --- Pouvoir royal (les 2 premières sont actives dès maintenant) ---
        add(Branch.ROYAL, "energy_pool", "Réserve draconique", "Augmente ton énergie draconique maximale.", "+10 % d'énergie max par niveau", 5, 1, 1, 1, null, 0, true);
        add(Branch.ROYAL, "energy_regen", "Flux draconique", "Accélère la régénération d'énergie.", "+10 % de régénération par niveau", 5, 1, 1, 3, "energy_pool", 1, true);
        add(Branch.ROYAL, "vitality", "Vitalité royale", "Augmente ta vie maximale.", "+1 cœur par niveau", 5, 1, 1, 2, "energy_pool", 2, true);
        add(Branch.ROYAL, "scales", "Écailles royales", "Durcit ta peau.", "+1 d'armure par niveau", 5, 1, 2, 5, "vitality", 1, true);
        add(Branch.ROYAL, "roar", "Rugissement royal", "Améliore le rugissement.", "+10 % de portée par niveau", 3, 2, 3, 25, "energy_regen", 2, true);
        add(Branch.ROYAL, "teleport", "Téléportation", "Améliore la téléportation.", "+4 blocs de portée par niveau", 3, 2, 3, 30, "energy_pool", 2, true);
        add(Branch.ROYAL, "aura", "Aura de la Reine", "Renforce l'aura royale.", "+10 % d'effet par niveau", 3, 2, 4, 45, "energy_pool", 3, true);
        add(Branch.ROYAL, "apocalypse", "Apocalypse draconique", "Libère l'Apocalypse.", "Débloque l'Apocalypse", 1, 5, 5, 70, "aura", 3, false);

        // --- Maîtrise Queen's Blade ---
        add(Branch.BLADE, "blade_attack", "Attaques de la lame", "Renforce les attaques de la Queen's Blade.", "+10 % de dégâts par niveau", 5, 1, 4, 45, null, 0, true);
        add(Branch.BLADE, "blade_wave", "Ondes d'énergie", "Renforce les ondes de la lame.", "+10 % de portée par niveau", 5, 2, 4, 48, "blade_attack", 1, true);
        add(Branch.BLADE, "blade_charge", "Lame chargée", "Charge la lame plus vite.", "-8 % de temps de charge par niveau", 3, 2, 4, 52, "blade_attack", 2, true);
        add(Branch.BLADE, "blade_cooldown", "Rythme de la lame", "Réduit les temps de recharge.", "-6 % de recharge par niveau", 5, 2, 5, 60, "blade_wave", 2, true);
        add(Branch.BLADE, "blade_ultimate", "Ultime de la lame", "Libère l'ultime de la lame.", "Débloque l'attaque ultime", 1, 5, 5, 70, "blade_cooldown", 3, true);

        // --- Dragon personnel ---
        add(Branch.DRAGON, "dragon_health", "Santé du dragon", "Dragon plus résistant.", "+10 % de santé par niveau", 5, 1, 3, 25, null, 0, false);
        add(Branch.DRAGON, "dragon_damage", "Dégâts du dragon", "Dragon plus puissant.", "+10 % de dégâts par niveau", 5, 1, 3, 28, "dragon_health", 1, false);
        add(Branch.DRAGON, "dragon_speed", "Vitesse du dragon", "Dragon plus rapide.", "+8 % de vitesse par niveau", 5, 1, 3, 30, "dragon_health", 1, false);
        add(Branch.DRAGON, "dragon_stamina", "Endurance du dragon", "Sprint plus long.", "+10 % d'endurance par niveau", 5, 1, 4, 40, "dragon_speed", 1, false);
        add(Branch.DRAGON, "dragon_ai", "Intelligence du dragon", "Dragon plus réactif.", "Améliore l'IA du dragon", 3, 2, 4, 45, "dragon_damage", 1, false);
    }

    public static Skill get(String id) {
        return id == null ? null : ALL.get(id);
    }

    public static List<Skill> all() {
        return Collections.unmodifiableList(new ArrayList<>(ALL.values()));
    }

    public static List<Skill> inBranch(Branch b) {
        List<Skill> out = new ArrayList<>();
        for (Skill s : ALL.values()) if (s.branch() == b) out.add(s);
        return out;
    }

    public static int level(PlayerData d, String id) {
        if (d.skills == null) return 0;
        return d.skills.getOrDefault(id, 0);
    }

    /**
     * Pourquoi la compétence ne peut pas être achetée maintenant ; null si elle le peut.
     * Utilisée par le serveur (validation) ET par le client (affichage du motif).
     */
    public static String blockReason(int stage, int playerLevel, int points, Map<String, Integer> levels, Skill s) {
        int current = levels.getOrDefault(s.id(), 0);
        if (!s.implemented()) return "Bientôt disponible";
        if (current >= s.maxLevel()) return "Niveau maximal atteint";
        if (stage < s.requiredStage()) return "Stade requis : " + Progression.stageName(s.requiredStage());
        if (playerLevel < s.requiredLevel()) return "Niveau requis : " + s.requiredLevel();
        if (s.prereq() != null && levels.getOrDefault(s.prereq(), 0) < s.prereqLevel()) {
            Skill p = ALL.get(s.prereq());
            return "Prérequis : " + (p == null ? s.prereq() : p.name()) + " niv. " + s.prereqLevel();
        }
        int cost = s.costOfNext(current);
        if (points < cost) return "Points insuffisants (coût : " + cost + ")";
        return null;
    }

    /** Achat serveur. Retourne null si réussi, sinon le message d'erreur. */
    public static String tryBuy(PlayerData d, String id) {
        if (!d.isDragon()) return "Réservé aux Dragons de naissance";
        Skill s = get(id);
        if (s == null) return "Compétence inconnue";
        if (d.skills == null) d.skills = new HashMap<>();
        String reason = blockReason(d.stage, d.level, d.skillPoints, d.skills, s);
        if (reason != null) return reason;
        int cost = s.costOfNext(d.skills.getOrDefault(id, 0));
        d.skillPoints -= cost;
        d.skills.merge(id, 1, Integer::sum);
        return null;
    }

    /** Points dépensés au total (somme des coûts de tous les niveaux achetés). */
    public static int spentPoints(PlayerData d) {
        if (d.skills == null) return 0;
        int total = 0;
        for (Map.Entry<String, Integer> e : d.skills.entrySet()) {
            Skill s = get(e.getKey());
            if (s == null) continue;
            for (int k = 0; k < e.getValue(); k++) total += s.costOfNext(k);
        }
        return total;
    }

    /** Réinitialisation : rembourse tous les points dépensés, efface les compétences. Retourne le remboursement. */
    public static int reset(PlayerData d) {
        int refund = spentPoints(d);
        d.skillPoints = (int) Math.min(1_000_000L, (long) d.skillPoints + refund);
        if (d.skills != null) d.skills.clear();
        Progression.clampEnergy(d); // l'énergie max a changé : on recalcule
        return refund;
    }

    /** Nettoyage au chargement : ids inconnus supprimés, niveaux ramenés dans [1, max]. */
    public static void sanitize(PlayerData d) {
        if (d.skills == null) d.skills = new HashMap<>();
        if (!d.isDragon()) {
            d.skills.clear();
            return;
        }
        Iterator<Map.Entry<String, Integer>> it = d.skills.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            Skill s = get(e.getKey());
            Integer lv = e.getValue();
            if (s == null || lv == null || lv <= 0) {
                it.remove();
            } else if (lv > s.maxLevel()) {
                e.setValue(s.maxLevel());
            }
        }
    }
}
