package com.dragonqueen.skills;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mise en page du réseau de compétences (coordonnées « monde », indépendantes de l'écran).
 * Le centre (0, 0) est le nœud d'origine « Sang draconique ». Chaque branche part dans une
 * direction (6 bras à 60°). Les positions sont calculées automatiquement depuis les prérequis :
 * ajouter une compétence dans Skills suffit à la placer sur la carte.
 *
 * Logique pure (aucune dépendance à Minecraft) : testable sans le jeu.
 */
public final class SkillLayout {
    private SkillLayout() {}

    public enum Rarity {
        SMALL("Petit", 5), MEDIUM("Moyen", 7), MAJOR("Majeur", 9),
        RARE("Rare", 10), LEGENDARY("Légendaire", 12), ULTIMATE("Ultime", 14);

        public final String label;
        /** Demi-côté du nœud en unités monde. */
        public final int radius;

        Rarity(String label, int radius) {
            this.label = label;
            this.radius = radius;
        }
    }

    public record Pos(double x, double y) {}

    private static final double RING_START = 70;
    private static final double RING_STEP = 52;
    private static final double LATERAL_STEP = 46;

    private static final Map<String, Pos> POS = new LinkedHashMap<>();

    static {
        Skills.Branch[] branches = Skills.Branch.values();
        for (int bi = 0; bi < branches.length; bi++) {
            Skills.Branch b = branches[bi];
            double angle = Math.toRadians(-90 + bi * 60.0);
            double dx = Math.cos(angle), dy = Math.sin(angle);
            double px = -dy, py = dx; // perpendiculaire (direction latérale)

            List<Skills.Skill> list = Skills.inBranch(b);
            Map<String, Integer> depth = new HashMap<>();
            for (Skills.Skill s : list) depth.put(s.id(), depthOf(s));

            // Regroupe par profondeur pour étaler les nœuds frères sur le côté.
            Map<Integer, List<Skills.Skill>> byDepth = new LinkedHashMap<>();
            for (Skills.Skill s : list) byDepth.computeIfAbsent(depth.get(s.id()), k -> new java.util.ArrayList<>()).add(s);

            for (Map.Entry<Integer, List<Skills.Skill>> e : byDepth.entrySet()) {
                int d = e.getKey();
                List<Skills.Skill> group = e.getValue();
                double r = RING_START + (d - 1) * RING_STEP;
                for (int j = 0; j < group.size(); j++) {
                    double lateral = (j - (group.size() - 1) / 2.0) * LATERAL_STEP;
                    POS.put(group.get(j).id(), new Pos(dx * r + px * lateral, dy * r + py * lateral));
                }
            }
        }
    }

    /** Profondeur dans la branche : 1 pour une compétence de départ, +1 par prérequis. */
    private static int depthOf(Skills.Skill s) {
        int d = 1;
        Skills.Skill cur = s;
        while (cur.prereq() != null && d < 50) {
            cur = Skills.get(cur.prereq());
            if (cur == null) break;
            d++;
        }
        return d;
    }

    public static Pos pos(String id) {
        return POS.get(id);
    }

    /** Direction de la branche (vecteur unitaire) et distance de son libellé. */
    public static Pos branchLabelPos(Skills.Branch b) {
        double angle = Math.toRadians(-90 + b.ordinal() * 60.0);
        return new Pos(Math.cos(angle) * (RING_START - 28), Math.sin(angle) * (RING_START - 28));
    }

    /** Rareté déduite du niveau requis : plus le niveau est haut, plus le nœud est rare. */
    public static Rarity rarity(Skills.Skill s) {
        int lv = s.requiredLevel();
        if (lv < 5) return Rarity.SMALL;
        if (lv < 15) return Rarity.MEDIUM;
        if (lv < 30) return Rarity.MAJOR;
        if (lv < 50) return Rarity.RARE;
        if (lv < 70) return Rarity.LEGENDARY;
        return Rarity.ULTIMATE;
    }
}
