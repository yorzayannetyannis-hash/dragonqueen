package com.dragonqueen.effects;

import com.dragonqueen.data.PlayerData;
import com.dragonqueen.skills.Skills;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Effets de gameplay réels des stades et des compétences, appliqués côté serveur avec des
 * modificateurs d'attributs Minecraft (santé, dégâts, vitesse, armure).
 *
 * Idempotent : n'écrit un modificateur que si sa valeur change, donc on peut l'appeler souvent
 * (chaque seconde) sans trafic réseau inutile. Cela couvre aussi la réapparition, le changement
 * de dimension et la reconnexion, car les modificateurs « transitoires » ne survivent pas.
 *
 * Bonus de stade (Dragons de naissance) : +1 cœur et +0,5 dégât par stade au-delà du 1er.
 * Compétences : griffes (+10 % dégâts), agilité (+6 % vitesse), vitalité (+1 cœur), écailles (+1 armure).
 */
public final class SkillEffects {
    private SkillEffects() {}

    private static void set(ServerPlayer p, Holder<Attribute> attr, String path, double amount,
                            AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        Identifier id = Identifier.fromNamespaceAndPath("dragonqueen", path);
        AttributeModifier cur = inst.getModifier(id);
        if (amount == 0) {
            if (cur != null) inst.removeModifier(id);
            return;
        }
        if (cur != null && cur.amount() == amount) return;
        inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
    }

    public static void apply(ServerPlayer p, PlayerData d) {
        // Humain infecté : bonus modestes (bien plus faibles que ceux d'un Dragon de naissance).
        int inf = d.origin() == com.dragonqueen.data.Origin.HUMAN ? d.infection : 0;
        set(p, Attributes.MAX_HEALTH, "infection_health", 1.0 * inf, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.ATTACK_DAMAGE, "infection_damage", 0.25 * inf, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.MOVEMENT_SPEED, "infection_speed", 0.02 * inf, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        boolean dragon = d.isDragon();
        int stageBonus = dragon ? Math.max(0, d.stage - 1) : 0;
        set(p, Attributes.MAX_HEALTH, "stage_health", 2.0 * stageBonus, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.ATTACK_DAMAGE, "stage_damage", 0.5 * stageBonus, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.ATTACK_DAMAGE, "claws", 0.10 * level(d, "claws"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(p, Attributes.MOVEMENT_SPEED, "agility", 0.06 * level(d, "agility"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(p, Attributes.MAX_HEALTH, "vitality", 2.0 * level(d, "vitality"), AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.ARMOR, "scales", 1.0 * level(d, "scales"), AttributeModifier.Operation.ADD_VALUE);
    }

    private static int level(PlayerData d, String id) {
        return d.isDragon() ? Skills.level(d, id) : 0;
    }
}
