package com.dragonqueen.infection;

import com.dragonqueen.DragonQueenMod;
import com.dragonqueen.data.Origin;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.data.PlayerDataStore;
import com.dragonqueen.progression.Progression;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Sang de Dragon — Infection. Règles (toutes côté serveur) :
 * - seul un Dragon de naissance (stade 2 minimum) peut proposer, sur un humain sain visé à moins de 8 blocs ;
 * - le joueur ciblé doit accepter (/sangdragon accept) dans les 30 secondes, sinon rien ne se passe ;
 * - anti-abus : 5 minutes de délai entre deux propositions d'un même Dragon, 10 minutes avant
 *   qu'un même joueur puisse recevoir une nouvelle proposition, et 40 d'énergie par proposition.
 */
public final class Infection {
    private Infection() {}

    public static final float COST = 40f;
    private static final long EXPIRY_MS = 30_000;
    private static final long INFECTOR_COOLDOWN_MS = 5 * 60_000;
    private static final long TARGET_COOLDOWN_MS = 10 * 60_000;
    private static final double RANGE = 8.0;

    private record Request(UUID infector, long expiresAt) {}

    private static final Map<UUID, Request> pending = new HashMap<>();
    private static final Map<UUID, Long> infectorCooldown = new HashMap<>();
    private static final Map<UUID, Long> targetCooldown = new HashMap<>();

    /** Un Dragon utilise le pouvoir : cherche le joueur visé et lui envoie la demande. */
    public static void propose(ServerPlayer dragon) {
        PlayerDataStore store = DragonQueenMod.store();
        if (store == null) return;
        PlayerData dd = store.get(dragon.getUUID());
        if (!dd.isDragon() || dd.stage < 2) return;
        long now = System.currentTimeMillis();
        Long cd = infectorCooldown.get(dragon.getUUID());
        if (cd != null && now - cd < INFECTOR_COOLDOWN_MS) {
            long left = (INFECTOR_COOLDOWN_MS - (now - cd)) / 1000;
            dragon.sendSystemMessage(Component.literal("§cSang de Dragon : encore " + left + " s de repos."));
            return;
        }
        ServerPlayer target = findTarget(dragon);
        if (target == null) {
            dragon.sendSystemMessage(Component.literal("§cSang de Dragon : vise un joueur à moins de 8 blocs."));
            return;
        }
        PlayerData td = store.get(target.getUUID());
        if (td.origin() != Origin.HUMAN || td.infection != 0) {
            dragon.sendSystemMessage(Component.literal("§cSang de Dragon : seul un humain non infecté peut être touché."));
            return;
        }
        Long tc = targetCooldown.get(target.getUUID());
        if (tc != null && now - tc < TARGET_COOLDOWN_MS) {
            dragon.sendSystemMessage(Component.literal("§cCe joueur a déjà reçu une proposition récemment."));
            return;
        }
        if (!Progression.tryConsumeEnergy(dd, COST)) {
            dragon.sendSystemMessage(Component.literal("§cPas assez d'énergie draconique (" + (int) COST + " requis)."));
            return;
        }
        infectorCooldown.put(dragon.getUUID(), now);
        targetCooldown.put(target.getUUID(), now);
        pending.put(target.getUUID(), new Request(dragon.getUUID(), now + EXPIRY_MS));
        com.dragonqueen.abilities.Abilities.notifyUse(dragon, 2, INFECTOR_COOLDOWN_MS);
        DragonQueenMod.syncProgress(dragon);
        dragon.sendSystemMessage(Component.literal("§5Proposition envoyée à §d" + target.getName().getString()
                + "§5 (30 s pour accepter)."));
        target.sendSystemMessage(Component.literal("§5" + dragon.getName().getString()
                + " te propose le §dSang de Dragon§5. Tape §d/sangdragon accept§5 pour accepter ou §d/sangdragon refuse§5 pour refuser (30 s)."));
    }

    /** Réponse du joueur ciblé. */
    public static void answer(ServerPlayer target, boolean accept) {
        PlayerDataStore store = DragonQueenMod.store();
        if (store == null) return;
        Request r = pending.remove(target.getUUID());
        if (r == null || System.currentTimeMillis() > r.expiresAt()) {
            target.sendSystemMessage(Component.literal("§cAucune proposition en attente."));
            return;
        }
        ServerPlayer dragon = target.level().getServer() == null ? null
                : target.level().getServer().getPlayerList().getPlayer(r.infector());
        if (!accept) {
            target.sendSystemMessage(Component.literal("§7Tu as refusé le Sang de Dragon."));
            if (dragon != null) dragon.sendSystemMessage(Component.literal("§7" + target.getName().getString() + " a refusé."));
            return;
        }
        PlayerData dd = dragon == null ? null : store.get(dragon.getUUID());
        if (dd == null || !dd.isDragon()) {
            target.sendSystemMessage(Component.literal("§cL'auteur de la proposition n'est plus disponible."));
            return;
        }
        PlayerData td = store.get(target.getUUID());
        if (!Progression.infect(td)) {
            target.sendSystemMessage(Component.literal("§cInfection impossible."));
            return;
        }
        store.markDirty(target.getUUID());
        store.saveNow(target.getUUID());
        DragonQueenMod.pushState(target);
        store.logAdmin("infection: " + dragon.getName().getString() + " -> " + target.getName().getString());
        if (target.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + 1.0, target.getZ(), 60, 0.5, 0.9, 0.5, 0.05);
            sl.sendParticles(ParticleTypes.PORTAL, target.getX(), target.getY() + 1.0, target.getZ(), 80, 0.5, 0.9, 0.5, 0.4);
        }
        target.sendSystemMessage(Component.literal("§5Le Sang de Dragon coule en toi. Tu es infecté (stade 1)."));
        dragon.sendSystemMessage(Component.literal("§5" + target.getName().getString() + " est maintenant infecté."));
    }

    public static void onDisconnect(UUID id) {
        pending.remove(id);
    }

    /** Joueur le plus proche de la ligne de visée, à moins de RANGE blocs. */
    private static ServerPlayer findTarget(ServerPlayer dragon) {
        Vec3 eye = dragon.getEyePosition();
        Vec3 look = dragon.getLookAngle();
        ServerPlayer best = null;
        double bestDot = 0.93;
        for (ServerPlayer p : dragon.level().getServer().getPlayerList().getPlayers()) {
            if (p == dragon || p.level() != dragon.level()) continue;
            Vec3 to = p.getEyePosition().subtract(eye);
            double dist = to.length();
            if (dist > RANGE || dist < 0.1) continue;
            double dot = to.normalize().dot(look);
            if (dot > bestDot) {
                bestDot = dot;
                best = p;
            }
        }
        return best;
    }
}
