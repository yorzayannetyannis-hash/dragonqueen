package com.dragonqueen.dragon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Dragon personnel d'un Dragon de naissance. Entièrement piloté par le serveur :
 * - sans cavalier : il vole autour de son propriétaire, le suit, et crache sur les monstres proches ;
 * - avec son propriétaire en selle : il suit la direction du regard (touches envoyées par le client),
 *   Espace = monter, Ctrl = accélérer (consomme l'endurance), regarder en bas = descendre.
 * Il disparaît si son propriétaire se déconnecte, change de dimension ou le rappelle (pas de sauvegarde).
 */
public class PersonalDragon extends PathfinderMob {
    public static final int FORWARD = 1, BACK = 2, LEFT = 4, RIGHT = 8, UP = 16, BOOST = 32;

    private UUID ownerId;
    private float stamina = 100f;
    private float maxStamina = 100f;
    private double baseSpeed = 0.55;
    private double attackDamage = 8.0;
    private double aiRange = 12.0;
    private int attackInterval = 20;
    private int attackCooldown = 0;

    public PersonalDragon(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 8.0);
    }

    /** Statistiques calculées à partir du stade et des compétences du propriétaire. */
    public void configure(UUID owner, double maxHealth, double damage, double speedMul, double staminaMax, int aiLevel) {
        this.ownerId = owner;
        var hp = this.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(maxHealth);
        this.setHealth((float) maxHealth);
        this.attackDamage = damage;
        this.baseSpeed = 0.55 * speedMul;
        this.maxStamina = (float) staminaMax;
        this.stamina = this.maxStamina;
        this.aiRange = 12.0 + 2.0 * aiLevel;
        this.attackInterval = Math.max(8, (int) Math.round(20 * (1.0 - 0.10 * aiLevel)));
    }

    public UUID ownerId() {
        return ownerId;
    }

    public float stamina() {
        return stamina;
    }

    public float maxStamina() {
        return maxStamina;
    }

    @Override
    public void tick() {
        if (this.level() instanceof ServerLevel sl) serverTick(sl);
        super.tick();
    }

    private void serverTick(ServerLevel sl) {
        ServerPlayer owner = ownerId == null ? null : sl.getServer().getPlayerList().getPlayer(ownerId);
        if (owner == null || !owner.isAlive() || owner.level() != sl) {
            this.discard();
            return;
        }
        if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.setHealth(Math.min(this.getMaxHealth(), this.getHealth() + 1.0f));
        }
        Entity rider = this.getFirstPassenger();
        if (rider == owner) {
            ridden(owner);
        } else {
            follow(sl, owner);
        }
        if (--attackCooldown <= 0) {
            attackCooldown = attackInterval;
            defend(sl, owner);
        }
    }

    /** Pilotage par le propriétaire en selle. */
    private void ridden(ServerPlayer owner) {
        int bits = DragonMount.input(ownerId);
        Vec3 look = owner.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        flat = flat.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : flat.normalize();
        Vec3 right = new Vec3(-flat.z, 0.0, flat.x);
        Vec3 v = Vec3.ZERO;
        if ((bits & FORWARD) != 0) v = v.add(look);
        if ((bits & BACK) != 0) v = v.subtract(flat.scale(0.5));
        if ((bits & LEFT) != 0) v = v.subtract(right);
        if ((bits & RIGHT) != 0) v = v.add(right);
        if ((bits & UP) != 0) v = v.add(0.0, 0.8, 0.0);
        boolean boosting = (bits & BOOST) != 0 && stamina > 1f && v.lengthSqr() > 0;
        double speed = baseSpeed * (boosting ? 2.0 : 1.0);
        Vec3 target = v.lengthSqr() > 1e-6 ? v.normalize().scale(speed) : Vec3.ZERO;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.65).add(target.scale(0.35)));
        if (boosting) stamina = Math.max(0f, stamina - 0.6f);
        else stamina = Math.min(maxStamina, stamina + 0.25f);
        float yaw = owner.getYRot();
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
        this.setXRot(owner.getXRot() * 0.4f);
    }

    /** Sans cavalier : rester autour du propriétaire, en volant. */
    private void follow(ServerLevel sl, ServerPlayer owner) {
        stamina = Math.min(maxStamina, stamina + 0.25f);
        double ang = this.tickCount * 0.03;
        Vec3 goal = owner.position().add(Math.cos(ang) * 4.0, 3.0, Math.sin(ang) * 4.0);
        Vec3 to = goal.subtract(this.position());
        double dist = to.length();
        if (dist > 48.0) {
            this.teleportTo(owner.getX(), owner.getY() + 3.0, owner.getZ());
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        double speed = Math.min(baseSpeed, dist * 0.08);
        this.setDeltaMovement(dist > 0.3 ? to.normalize().scale(speed) : Vec3.ZERO);
        Vec3 d = this.getDeltaMovement();
        if (d.horizontalDistanceSqr() > 1e-4) {
            float yaw = (float) (Math.toDegrees(Math.atan2(-d.x, d.z)));
            this.setYRot(yaw);
            this.setYBodyRot(yaw);
            this.setYHeadRot(yaw);
        }
    }

    /** Défend son propriétaire : crache sur le monstre le plus proche. */
    private void defend(ServerLevel sl, ServerPlayer owner) {
        LivingEntity target = null;
        double best = Double.MAX_VALUE;
        for (Monster m : sl.getEntitiesOfClass(Monster.class, owner.getBoundingBox().inflate(aiRange))) {
            if (!m.isAlive()) continue;
            double d = m.distanceToSqr(this);
            if (d < best) {
                best = d;
                target = m;
            }
        }
        if (target == null || best > 16.0 * 16.0) return;
        Vec3 from = this.position().add(0.0, 1.2, 0.0);
        Vec3 to = target.position().add(0.0, target.getBbHeight() / 2, 0.0);
        Vec3 dir = to.subtract(from);
        double len = dir.length();
        for (double t = 1.0; t < len; t += 0.9) {
            Vec3 p = from.add(dir.scale(t / len));
            sl.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 2, 0.15, 0.15, 0.15, 0.02);
        }
        sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_SHOOT,
                SoundSource.NEUTRAL, 1.0f, 1.0f);
        target.hurtServer(sl, sl.damageSources().mobAttack(this), (float) attackDamage);
    }
}
