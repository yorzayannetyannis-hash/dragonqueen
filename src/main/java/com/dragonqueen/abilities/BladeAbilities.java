package com.dragonqueen.abilities;

import com.dragonqueen.DragonQueenMod;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.item.ModItems;
import com.dragonqueen.progression.Progression;
import com.dragonqueen.skills.Skills;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Techniques de la Queen's Blade : dégainer/ranger (13), lame chargée (10 = début de charge, 11 = relâchement)
 * et ultime (12). Tout est validé par le serveur : Dragon de naissance, stade, lame en main, énergie, recharge.
 */
final class BladeAbilities {
    private BladeAbilities() {}

    private static final long MAX_CHARGE_MS = 2500;
    private static final long CHARGE_TIMEOUT_MS = 10_000;
    private static final Map<UUID, Long> chargeStart = new HashMap<>();
    private static final Map<String, Long> lastUse = new HashMap<>();

    static boolean use(ServerPlayer p, PlayerData d, int id) {
        if (!d.isDragon() || d.stage < 4 || !(p.level() instanceof ServerLevel sl)) return true;
        switch (id) {
            case 13 -> toggleSheath(p, d, sl);
            case 10 -> {
                if (holdsBlade(p)) {
                    chargeStart.put(p.getUUID(), System.currentTimeMillis());
                } else {
                    p.sendSystemMessage(Component.literal("§cIl faut tenir la Queen's Blade en main."));
                }
            }
            case 11 -> release(p, d, sl);
            case 12 -> ultimate(p, d, sl);
            default -> { }
        }
        return true;
    }

    private static boolean holdsBlade(ServerPlayer p) {
        return p.getMainHandItem().is(ModItems.QUEEN_BLADE);
    }

    private static void toggleSheath(ServerPlayer p, PlayerData d, ServerLevel sl) {
        long now = System.currentTimeMillis();
        Long last = lastUse.get(p.getUUID() + ":13");
        if (last != null && now - last < 1000) return;
        lastUse.put(p.getUUID() + ":13", now);
        if (holdsBlade(p)) {
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            d.bladeSheathed = true;
            d.bladeGiven = true;
            p.sendSystemMessage(Component.literal("§5Tu ranges la Queen's Blade."));
        } else if (d.bladeSheathed) {
            ItemStack cur = p.getMainHandItem().copy();
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            if (!cur.isEmpty() && !p.getInventory().add(cur)) {
                p.setItemInHand(InteractionHand.MAIN_HAND, cur); // inventaire plein : on ne change rien
                p.sendSystemMessage(Component.literal("§cInventaire plein : libère une place pour dégainer."));
                return;
            }
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.QUEEN_BLADE));
            d.bladeSheathed = false;
            p.sendSystemMessage(Component.literal("§5Tu dégaines la Queen's Blade."));
        } else {
            p.sendSystemMessage(Component.literal("§cTu n'as pas de lame rangée à dégainer."));
            return;
        }
        sl.sendParticles(ParticleTypes.WITCH, p.getX(), p.getY() + 1.2, p.getZ(), 25, 0.4, 0.5, 0.4, 0.05);
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX(), p.getY() + 1.2, p.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        Abilities.notifyUse(p, 13, 1000);
        DragonQueenMod.store().markDirty(p.getUUID());
        DragonQueenMod.store().saveNow(p.getUUID());
    }

    private static void release(ServerPlayer p, PlayerData d, ServerLevel sl) {
        Long start = chargeStart.remove(p.getUUID());
        if (start == null || !holdsBlade(p)) return;
        long now = System.currentTimeMillis();
        long held = now - start;
        if (held < 300 || held > CHARGE_TIMEOUT_MS) return;
        double maxMs = MAX_CHARGE_MS * (1.0 - 0.08 * Skills.level(d, "blade_charge"));
        double level = Math.min(1.0, held / maxMs);
        Long last = lastUse.get(p.getUUID() + ":10");
        long cd = (long) (6000 * (1.0 - 0.06 * Skills.level(d, "blade_cooldown")));
        if (last != null && now - last < cd) return;
        if (!Progression.tryConsumeEnergy(d, 45f)) {
            p.sendSystemMessage(Component.literal("§cPas assez d'énergie draconique (45 requis)."));
            return;
        }
        lastUse.put(p.getUUID() + ":10", now);
        double dmg = (10 + 3.0 * d.stage) * (1 + 2.0 * level) * (1 + 0.10 * Skills.level(d, "blade_attack"));
        double range = (8 + 8 * level) * (1 + 0.10 * Skills.level(d, "blade_wave"));
        Abilities.bladeWave(p, sl, range, dmg);
        Abilities.notifyUse(p, 10, cd);
        DragonQueenMod.syncProgress(p);
    }

    private static void ultimate(ServerPlayer p, PlayerData d, ServerLevel sl) {
        if (d.stage < 5 || Skills.level(d, "blade_ultimate") < 1) {
            p.sendSystemMessage(Component.literal("§cIl faut le stade 5 et la compétence « Ultime de la lame »."));
            return;
        }
        if (!holdsBlade(p)) {
            p.sendSystemMessage(Component.literal("§cIl faut tenir la Queen's Blade en main."));
            return;
        }
        long now = System.currentTimeMillis();
        long cd = (long) (40000 * (1.0 - 0.06 * Skills.level(d, "blade_cooldown")));
        Long last = lastUse.get(p.getUUID() + ":12");
        if (last != null && now - last < cd) return;
        if (!Progression.tryConsumeEnergy(d, 100f)) {
            p.sendSystemMessage(Component.literal("§cPas assez d'énergie draconique (100 requis)."));
            return;
        }
        lastUse.put(p.getUUID() + ":12", now);
        double dmg = (20 + 5.0 * d.stage) * (1 + 0.10 * Skills.level(d, "blade_attack"));
        double radius = 14.0;
        for (int ring = 1; ring <= 7; ring++) {
            double r = ring * 2.0;
            int n = 12 + ring * 6;
            for (int i = 0; i < n; i++) {
                double a = i * (Math.PI * 2 / n);
                sl.sendParticles(ParticleTypes.WITCH, p.getX() + Math.cos(a) * r, p.getY() + 0.4, p.getZ() + Math.sin(a) * r,
                        1, 0.1, 0.1, 0.1, 0.0);
                if (i % 3 == 0) {
                    sl.sendParticles(ParticleTypes.END_ROD, p.getX() + Math.cos(a) * r, p.getY() + 1.0, p.getZ() + Math.sin(a) * r,
                            1, 0.0, 0.3, 0.0, 0.02);
                }
            }
        }
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.getX(), p.getY() + 1.0, p.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(radius))) {
            if (!Abilities.hittable(p, e) || e.distanceTo(p) > radius) continue;
            e.hurtServer(sl, sl.damageSources().indirectMagic(p, p), (float) dmg);
            Abilities.pushAway(e, p.getX(), p.getZ(), 1.5);
        }
        Abilities.notifyUse(p, 12, cd);
        DragonQueenMod.syncProgress(p);
    }

    /** Particules d'accumulation pendant qu'un Dragon charge sa lame (appelé toutes les 10 ticks). */
    static void tickCharging(ServerPlayer p) {
        Long start = chargeStart.get(p.getUUID());
        if (start == null) return;
        if (System.currentTimeMillis() - start > CHARGE_TIMEOUT_MS) {
            chargeStart.remove(p.getUUID());
            return;
        }
        if (p.level() instanceof ServerLevel sl) {
            double k = Math.min(1.0, (System.currentTimeMillis() - start) / (double) MAX_CHARGE_MS);
            sl.sendParticles(ParticleTypes.WITCH, p.getX(), p.getY() + 1.0, p.getZ(), 4 + (int) (10 * k), 0.4, 0.8, 0.4, 0.05);
            if (k >= 1.0) sl.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 6, 0.3, 0.7, 0.3, 0.05);
        }
    }

    static void onDisconnect(UUID id) {
        chargeStart.remove(id);
    }
}
