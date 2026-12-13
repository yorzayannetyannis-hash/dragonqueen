package com.dragonqueen.abilities;

import com.dragonqueen.DragonQueenMod;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.progression.Progression;
import com.dragonqueen.skills.Skills;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pouvoirs offensifs (Souffle de l'End, Flammes draconiques, Rugissement royal). Tout est calculé côté
 * serveur : stade, énergie, temps de recharge, dégâts. Les créatures non-joueurs sont les seules touchées
 * (pas de PvP involontaire). Les compétences de l'arbre modifient réellement dégâts, portée et coût.
 */
public final class Abilities {
    private Abilities() {}

    private static final Map<String, Long> lastUse = new HashMap<>();

    /** Rend true si le pouvoir a été géré (même refusé) ; false si l'id n'est pas un pouvoir offensif. */
    public static boolean use(ServerPlayer p, PlayerData d, int powerId) {
        if (powerId == 14) {
            if (d.isDragon() && com.dragonqueen.dragon.DragonMount.toggle(p, d, false)) {
                notifyUse(p, 14, 3000);
                DragonQueenMod.syncProgress(p);
            }
            return true;
        }
        if (powerId >= 10 && powerId <= 13) return BladeAbilities.use(p, d, powerId);
        if (powerId < 3 || powerId > 9) return false;
        PowerInfo.Power pw = PowerInfo.get(powerId);
        if (pw == null || !d.isDragon() || d.stage < pw.minStage() || !(p.level() instanceof ServerLevel sl)) return true;
        String key = p.getUUID() + ":" + powerId;
        long now = System.currentTimeMillis();
        long cdMs = (long) (pw.cooldownMs() * (powerId == 9 ? 1.0 - 0.06 * Skills.level(d, "blade_cooldown") : 1.0));
        Long last = lastUse.get(key);
        if (last != null && now - last < cdMs) return true;
        if (powerId == 9 && !p.getMainHandItem().is(com.dragonqueen.item.ModItems.QUEEN_BLADE)) {
            p.sendSystemMessage(Component.literal("§cIl faut tenir la Queen's Blade en main."));
            return true;
        }

        double costMul = powerId == 3 || powerId == 4 ? 1.0 - 0.08 * Skills.level(d, "breath_cost") : 1.0;
        float cost = (float) (pw.cost() * costMul);
        if (!Progression.tryConsumeEnergy(d, cost)) {
            p.sendSystemMessage(Component.literal("§cPas assez d'énergie draconique (" + Math.round(cost) + " requis)."));
            return true;
        }
        lastUse.put(key, now);
        double magic = 1.0 + 0.10 * Skills.level(d, "magic");
        switch (powerId) {
            case 3 -> cone(p, sl, d, 10 + 2 * Skills.level(d, "breath_range"),
                    (5 + 1.5 * d.stage) * (1 + 0.10 * Skills.level(d, "end_breath")) * magic, false);
            case 4 -> cone(p, sl, d, 8 + 2 * Skills.level(d, "breath_range"),
                    (3 + d.stage) * (1 + 0.10 * Skills.level(d, "flames")) * magic, true);
            case 5 -> roar(p, sl, d, 7 * (1 + 0.10 * Skills.level(d, "roar")), (4 + d.stage) * magic);
            case 6 -> claws(p, sl, (4 + 1.2 * d.stage) * (1 + 0.10 * Skills.level(d, "claws")));
            case 7 -> explosion(p, sl, 5 * (1 + 0.10 * Skills.level(d, "explosion")), (8 + 3.0 * d.stage) * magic);
            case 8 -> aura(p, sl, 1 + 0.10 * Skills.level(d, "aura"));
            case 9 -> bladeWave(p, sl, 12 * (1 + 0.10 * Skills.level(d, "blade_wave")),
                    (8 + 2.0 * d.stage) * (1 + 0.10 * Skills.level(d, "blade_attack")));
            default -> { }
        }
        notifyUse(p, powerId, cdMs);
        DragonQueenMod.syncProgress(p);
        return true;
    }

    private static net.minecraft.sounds.SoundEvent soundFor(int id) {
        return switch (id) {
            case 1 -> net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT;
            case 2 -> net.minecraft.sounds.SoundEvents.ZOMBIE_VILLAGER_CURE;
            case 3 -> net.minecraft.sounds.SoundEvents.ENDER_DRAGON_SHOOT;
            case 4 -> net.minecraft.sounds.SoundEvents.BLAZE_SHOOT;
            case 5 -> net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL;
            case 7 -> net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER;
            case 8 -> net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE;
            default -> net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP;
        };
    }

    /** Son, temps de recharge affiché sur le HUD du lanceur, animation de lancement pour les joueurs proches. */
    public static void notifyUse(ServerPlayer p, int powerId, long cooldownMs) {
        if (!(p.level() instanceof ServerLevel sl)) return;
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), soundFor(powerId),
                net.minecraft.sounds.SoundSource.PLAYERS, powerId == 5 ? 1.6f : 1.0f, powerId == 5 ? 0.8f : 1.0f);
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p,
                new com.dragonqueen.network.ModPackets.CooldownS2C(powerId, (int) Math.min(Integer.MAX_VALUE, cooldownMs)));
        com.dragonqueen.network.ModPackets.CastS2C cast = new com.dragonqueen.network.ModPackets.CastS2C(p.getUUID(), powerId);
        for (ServerPlayer o : sl.getServer().getPlayerList().getPlayers()) {
            if (o.level() == sl && o.distanceTo(p) < 64.0f) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(o, cast);
            }
        }
    }

    /** Son et particules d'une évolution de stade. */
    public static void playEvolveEffect(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel sl)) return;
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL,
                net.minecraft.sounds.SoundSource.PLAYERS, 1.5f, 0.7f);
        sl.sendParticles(ParticleTypes.WITCH, p.getX(), p.getY() + 1.0, p.getZ(), 80, 0.6, 1.0, 0.6, 0.1);
        sl.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1.0, p.getZ(), 120, 0.6, 1.0, 0.6, 0.8);
        sl.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 30, 0.4, 1.2, 0.4, 0.1);
    }

    /** Remet la Queen's Blade : automatiquement une seule fois au stade 5, ou à la demande d'un admin. */
    public static boolean grantBlade(ServerPlayer p, PlayerData d, boolean force) {
        if (!d.isDragon()) return false;
        if (!force && (d.bladeGiven || d.stage < 5)) return false;
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(com.dragonqueen.item.ModItems.QUEEN_BLADE);
        if (!p.getInventory().add(stack)) {
            p.sendSystemMessage(Component.literal("§cInventaire plein : libère une place puis recommence."));
            return false;
        }
        d.bladeGiven = true;
        p.sendSystemMessage(Component.literal("§5La §dQueen's Blade§5 est à toi."));
        return true;
    }

    /** Vague d'énergie : ligne de dégâts devant le joueur. */
    static void bladeWave(ServerPlayer p, ServerLevel sl, double len, double dmg) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        for (double t = 1.0; t <= len; t += 0.7) {
            Vec3 pt = eye.add(look.scale(t));
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, pt.x, pt.y, pt.z, 1, 0.1, 0.1, 0.1, 0.0);
            sl.sendParticles(ParticleTypes.WITCH, pt.x, pt.y, pt.z, 2, 0.25, 0.25, 0.25, 0.02);
        }
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(len))) {
            if (!hittable(p, e)) continue;
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
            double along = to.dot(look);
            if (along < 0 || along > len) continue;
            double perp = to.subtract(look.scale(along)).length();
            if (perp > 1.8) continue;
            e.hurtServer(sl, sl.damageSources().indirectMagic(p, p), (float) dmg);
        }
    }

    static boolean hittable(Player self, LivingEntity e) {
        return e != self && e.isAlive() && !(e instanceof Player);
    }

    /** Souffle en cône devant le joueur ; `fire` = flammes (met le feu) sinon souffle de l'End. */
    private static void cone(ServerPlayer p, ServerLevel sl, PlayerData d, double range, double dmg, boolean fire) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        for (double t = 1.0; t <= range; t += 0.8) {
            Vec3 pt = eye.add(look.scale(t));
            if (fire) {
                sl.sendParticles(ParticleTypes.FLAME, pt.x, pt.y, pt.z, 3, 0.15 + t * 0.03, 0.15 + t * 0.03, 0.15 + t * 0.03, 0.01);
            } else {
                sl.sendParticles(ParticleTypes.WITCH, pt.x, pt.y, pt.z, 3, 0.2 + t * 0.03, 0.2 + t * 0.03, 0.2 + t * 0.03, 0.01);
                sl.sendParticles(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 1, 0.1, 0.1, 0.1, 0.02);
            }
        }
        List<LivingEntity> near = sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range));
        for (LivingEntity e : near) {
            if (!hittable(p, e)) continue;
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
            double dist = to.length();
            if (dist > range || dist < 0.01 || to.normalize().dot(look) < 0.8) continue;
            e.hurtServer(sl, sl.damageSources().indirectMagic(p, p), (float) dmg);
            if (fire) e.igniteForSeconds(4);
        }
    }

    /** Onde de choc autour du joueur : dégâts et recul. */
    private static void roar(ServerPlayer p, ServerLevel sl, PlayerData d, double radius, double dmg) {
        for (int i = 0; i < 36; i++) {
            double a = i * (Math.PI * 2 / 36);
            for (double r = 1.5; r <= radius; r += 1.5) {
                sl.sendParticles(ParticleTypes.WITCH, p.getX() + Math.cos(a) * r, p.getY() + 0.5, p.getZ() + Math.sin(a) * r,
                        1, 0.05, 0.05, 0.05, 0.0);
            }
        }
        sl.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + 1.0, p.getZ(), 30, 0.6, 0.6, 0.6, 0.1);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(radius))) {
            if (!hittable(p, e) || e.distanceTo(p) > radius) continue;
            e.hurtServer(sl, sl.damageSources().indirectMagic(p, p), (float) dmg);
            pushAway(e, p.getX(), p.getZ(), 1.2);
        }
    }

    /** Griffes draconiques : large coup de griffes devant le joueur. */
    private static void claws(ServerPlayer p, ServerLevel sl, double dmg) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        Vec3 c = eye.add(look.scale(2.0));
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y, c.z, 3, 0.6, 0.3, 0.6, 0.0);
        sl.sendParticles(ParticleTypes.WITCH, c.x, c.y, c.z, 14, 0.7, 0.4, 0.7, 0.05);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4.5))) {
            if (!hittable(p, e)) continue;
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
            double dist = to.length();
            if (dist > 4.5 || dist < 0.01 || to.normalize().dot(look) < 0.45) continue;
            e.hurtServer(sl, sl.damageSources().indirectMagic(p, p), (float) dmg);
        }
    }

    /** Explosion draconique : explosion magique à l'endroit visé (sans détruire de blocs). */
    private static void explosion(ServerPlayer p, ServerLevel sl, double radius, double dmg) {
        net.minecraft.world.phys.HitResult hit = p.pick(20.0, 1.0f, false);
        Vec3 at = hit.getLocation();
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        sl.sendParticles(ParticleTypes.WITCH, at.x, at.y + 0.8, at.z, 80, radius * 0.4, 0.6, radius * 0.4, 0.1);
        sl.sendParticles(ParticleTypes.PORTAL, at.x, at.y + 0.8, at.z, 80, radius * 0.4, 0.8, radius * 0.4, 0.5);
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(at, at).inflate(radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (!hittable(p, e) || e.position().distanceTo(at) > radius) continue;
            e.hurtServer(sl, sl.damageSources().indirectMagic(p, p), (float) dmg);
            pushAway(e, at.x, at.z, 0.8);
        }
    }

    /** Aura de la Reine : vitesse, force et résistance temporaires, avec ondes violettes. */
    private static void aura(ServerPlayer p, ServerLevel sl, double power) {
        int ticks = (int) Math.round(200 * power); // 10 s de base
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, ticks, 1));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.STRENGTH, ticks, 0));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, ticks, 0));
        for (int ring = 1; ring <= 4; ring++) {
            for (int i = 0; i < 24; i++) {
                double a = i * (Math.PI * 2 / 24);
                sl.sendParticles(ParticleTypes.WITCH, p.getX() + Math.cos(a) * ring, p.getY() + 0.2 + ring * 0.3,
                        p.getZ() + Math.sin(a) * ring, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        sl.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 20, 0.5, 0.9, 0.5, 0.05);
    }

    /** Appelé toutes les 10 ticks : particules de charge de la lame. */
    public static void tickCharging(ServerPlayer p) {
        BladeAbilities.tickCharging(p);
    }

    public static void onDisconnect(java.util.UUID id) {
        BladeAbilities.onDisconnect(id);
    }

    /** Repousse une créature à l'opposé d'un point (recul maison, indépendant des changements d'API). */
    static void pushAway(LivingEntity e, double fromX, double fromZ, double strength) {
        double dx = e.getX() - fromX, dz = e.getZ() - fromZ;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1e-4) {
            dx = 1.0;
            dz = 0.0;
            len = 1.0;
        }
        e.push(dx / len * strength, 0.35, dz / len * strength);
    }
}
