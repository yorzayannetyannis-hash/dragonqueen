package com.dragonqueen.dragon;

import com.dragonqueen.DragonQueenMod;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.network.ModPackets;
import com.dragonqueen.progression.Progression;
import com.dragonqueen.skills.Skills;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Gestion serveur du dragon personnel : invocation, rappel, touches du cavalier, état envoyé au HUD. */
public final class DragonMount {
    private DragonMount() {}

    public static final int MIN_STAGE = 3;
    public static final float SUMMON_COST = 30f;
    private record Input(int bits, long at) {}

    private static final Map<UUID, UUID> dragons = new HashMap<>(); // propriétaire -> entité
    private static final Map<UUID, Input> inputs = new HashMap<>();
    private static final Map<UUID, Boolean> statusShown = new HashMap<>();

    public static void setInput(UUID player, int bits) {
        inputs.put(player, new Input(bits & 63, System.currentTimeMillis()));
    }

    /** Touches du cavalier (0 si l'information est périmée : le client en envoie régulièrement). */
    static int input(UUID player) {
        Input in = inputs.get(player);
        if (in == null || System.currentTimeMillis() - in.at() > 1000) return 0;
        return in.bits();
    }

    public static PersonalDragon find(ServerPlayer p) {
        UUID eid = dragons.get(p.getUUID());
        if (eid == null) return null;
        for (ServerLevel lvl : p.level().getServer().getAllLevels()) {
            Entity e = lvl.getEntity(eid);
            if (e instanceof PersonalDragon d && d.isAlive()) return d;
        }
        dragons.remove(p.getUUID());
        return null;
    }

    /** Touche J : invoque le dragon, ou le rappelle s'il existe déjà. */
    public static boolean toggle(ServerPlayer p, PlayerData d, boolean force) {
        if (!d.isDragon()) return false;
        PersonalDragon existing = find(p);
        if (existing != null) {
            recall(p);
            p.sendSystemMessage(Component.literal("§5Ton dragon est rappelé."));
            return true;
        }
        if (!force && d.stage < MIN_STAGE) {
            p.sendSystemMessage(Component.literal("§cIl faut le stade " + MIN_STAGE + " pour invoquer ton dragon."));
            return false;
        }
        if (!force && !Progression.tryConsumeEnergy(d, SUMMON_COST)) {
            p.sendSystemMessage(Component.literal("§cPas assez d'énergie draconique (" + (int) SUMMON_COST + " requis)."));
            return false;
        }
        if (!(p.level() instanceof ServerLevel sl)) return false;
        PersonalDragon dragon = new PersonalDragon(ModEntities.PERSONAL_DRAGON, sl);
        Vec3 look = p.getLookAngle();
        double x = p.getX() + look.x * 3.0, z = p.getZ() + look.z * 3.0, y = p.getY() + 1.0;
        dragon.setPos(x, y, z);
        dragon.setYRot(p.getYRot());
        double hpLvl = Skills.level(d, "dragon_health");
        dragon.configure(p.getUUID(),
                60.0 * (1 + 0.10 * hpLvl) * (1 + 0.10 * d.stage),
                (6.0 + 2.0 * d.stage) * (1 + 0.10 * Skills.level(d, "dragon_damage")),
                1 + 0.08 * Skills.level(d, "dragon_speed"),
                100.0 * (1 + 0.10 * Skills.level(d, "dragon_stamina")),
                Skills.level(d, "dragon_ai"));
        dragon.setCustomName(Component.literal("Dragon de " + p.getName().getString()));
        sl.addFreshEntity(dragon);
        dragons.put(p.getUUID(), dragon.getUUID());
        // Cercle magique d'invocation autour du point d'apparition
        for (int ring = 1; ring <= 3; ring++) {
            for (int i = 0; i < 24; i++) {
                double a = i * (Math.PI * 2 / 24);
                sl.sendParticles(ParticleTypes.WITCH, x + Math.cos(a) * ring * 1.2, p.getY() + 0.2, z + Math.sin(a) * ring * 1.2,
                        1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        sl.sendParticles(ParticleTypes.PORTAL, x, y + 0.5, z, 80, 1.0, 0.8, 1.0, 0.6);
        p.sendSystemMessage(Component.literal("§5Ton dragon répond à l'appel. Clic droit dessus pour le monter."));
        return true;
    }

    public static void recall(ServerPlayer p) {
        PersonalDragon d = find(p);
        dragons.remove(p.getUUID());
        if (d != null) d.discard();
    }

    /** Appelé toutes les 10 ticks : envoie l'état du dragon au HUD de son propriétaire. */
    public static void tick(ServerPlayer p) {
        PersonalDragon d = find(p);
        if (d == null) {
            if (Boolean.TRUE.equals(statusShown.remove(p.getUUID()))) {
                ServerPlayNetworking.send(p, new ModPackets.DragonStatusS2C(0f, 0f, 0f, 0f, false));
            }
            return;
        }
        statusShown.put(p.getUUID(), true);
        ServerPlayNetworking.send(p, new ModPackets.DragonStatusS2C(d.getHealth(), d.getMaxHealth(),
                d.stamina(), d.maxStamina(), p.getVehicle() == d));
    }

    public static void onDisconnect(ServerPlayer p) {
        recall(p);
        inputs.remove(p.getUUID());
        statusShown.remove(p.getUUID());
    }
}
