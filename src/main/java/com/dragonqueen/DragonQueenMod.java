package com.dragonqueen;

import com.dragonqueen.command.DragonQueenCommand;
import com.dragonqueen.data.Origin;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.data.PlayerDataStore;
import com.dragonqueen.effects.SkillEffects;
import com.dragonqueen.network.ModPackets;
import com.dragonqueen.progression.Progression;
import com.dragonqueen.skills.Skills;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DragonQueenMod implements ModInitializer {
    public static final String MOD_ID = "dragonqueen";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Sauvegarde groupée toutes les 5 minutes (6000 ticks). */
    private static final int AUTOSAVE_INTERVAL_TICKS = 6000;
    /** Régénération d'énergie : une fois par seconde. */
    private static final int REGEN_INTERVAL_TICKS = 20;
    /** Plafond d'XP par mise à mort, anti-abus (ex. boss à très grande vie). */
    private static final int MAX_XP_PER_KILL = 500;

    private static PlayerDataStore store;
    private static int saveTicks = 0;
    private static int regenTicks = 0;
    private static int auraTicks = 0;

    public static PlayerDataStore store() {
        return store;
    }

    @Override
    public void onInitialize() {
        com.dragonqueen.item.ModItems.register();
        com.dragonqueen.dragon.ModEntities.register();
        PayloadTypeRegistry.clientboundPlay().register(ModPackets.OpenSelectionS2C.TYPE, ModPackets.OpenSelectionS2C.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ModPackets.SyncOriginS2C.TYPE, ModPackets.SyncOriginS2C.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ModPackets.SyncProgressS2C.TYPE, ModPackets.SyncProgressS2C.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ModPackets.SyncSkillsS2C.TYPE, ModPackets.SyncSkillsS2C.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ModPackets.DragonStatusS2C.TYPE, ModPackets.DragonStatusS2C.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ModPackets.MountInputC2S.TYPE, ModPackets.MountInputC2S.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ModPackets.CooldownS2C.TYPE, ModPackets.CooldownS2C.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ModPackets.CastS2C.TYPE, ModPackets.CastS2C.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ModPackets.SyncStagesS2C.TYPE, ModPackets.SyncStagesS2C.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ModPackets.UsePowerC2S.TYPE, ModPackets.UsePowerC2S.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ModPackets.ChooseOriginC2S.TYPE, ModPackets.ChooseOriginC2S.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ModPackets.BuySkillC2S.TYPE, ModPackets.BuySkillC2S.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ModPackets.ResetSkillsC2S.TYPE, ModPackets.ResetSkillsC2S.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ModPackets.ChooseOriginC2S.TYPE, (payload, context) ->
                handleChoice(context.player(), payload.originId()));

        ServerPlayNetworking.registerGlobalReceiver(ModPackets.BuySkillC2S.TYPE, (payload, context) ->
                handleBuy(context.player(), payload.id()));
        ServerPlayNetworking.registerGlobalReceiver(ModPackets.MountInputC2S.TYPE, (payload, context) ->
                com.dragonqueen.dragon.DragonMount.setInput(context.player().getUUID(), payload.bits()));
        // Clic droit sur son dragon : monter en selle (propriétaire uniquement).
        net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (entity instanceof com.dragonqueen.dragon.PersonalDragon dragon && player instanceof ServerPlayer sp) {
                if (dragon.ownerId() != null && dragon.ownerId().equals(sp.getUUID())) {
                    sp.startRiding(dragon);
                    return net.minecraft.world.InteractionResult.SUCCESS;
                }
                sp.sendSystemMessage(Component.literal("§cCe dragon ne te reconnaît pas."));
                return net.minecraft.world.InteractionResult.FAIL;
            }
            return net.minecraft.world.InteractionResult.PASS;
        });
        ServerPlayNetworking.registerGlobalReceiver(ModPackets.UsePowerC2S.TYPE, (payload, context) ->
                handlePower(context.player(), payload.powerId()));
        ServerPlayNetworking.registerGlobalReceiver(ModPackets.ResetSkillsC2S.TYPE, (payload, context) ->
                handleReset(context.player()));

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            store = new PlayerDataStore(server.getWorldPath(LevelResource.ROOT));
            saveTicks = 0;
            regenTicks = 0;
            auraTicks = 0;
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (store != null) store.saveAll();
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> store = null);

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (store == null) return;
            // Aura violette autour des Dragons : plus le stade est haut, plus elle est dense (visible de tous).
            if (++auraTicks >= 10) {
                auraTicks = 0;
                for (ServerPlayer fp : server.getPlayerList().getPlayers()) {
                    com.dragonqueen.flight.Flight.tick(fp, store.get(fp.getUUID()));
                    com.dragonqueen.abilities.Abilities.tickCharging(fp);
                    com.dragonqueen.dragon.DragonMount.tick(fp);
                }
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    PlayerData d = store.get(p.getUUID());
                    if (!d.isDragon() || !(p.level() instanceof ServerLevel sl)) continue;
                    sl.sendParticles(ParticleTypes.WITCH, p.getX(), p.getY() + 1.0, p.getZ(), d.stage, 0.4, 0.7, 0.4, 0.01);
                    if (d.stage >= 3) {
                        sl.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1.0, p.getZ(), d.stage * 3, 0.5, 0.8, 0.5, 0.2);
                    }
                }
            }
            if (++regenTicks >= REGEN_INTERVAL_TICKS) {
                regenTicks = 0;
                // Apparence : le stade de chaque Dragon en ligne est envoyé à tous les joueurs.
                java.util.Map<java.util.UUID, Integer> stages = new java.util.HashMap<>();
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    PlayerData d = store.get(p.getUUID());
                    if (d.isDragon()) stages.put(p.getUUID(), d.stage);
                    else if (d.infection > 0) stages.put(p.getUUID(), -d.infection); // négatif = humain infecté
                }
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    ServerPlayNetworking.send(p, new ModPackets.SyncStagesS2C(stages));
                }
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    PlayerData d = store.get(p.getUUID());
                    // La Queen's Blade est réservée aux Dragons de naissance : elle quitte la main des autres.
                    if (!d.isDragon() && p.getMainHandItem().is(com.dragonqueen.item.ModItems.QUEEN_BLADE)) {
                        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                        p.sendSystemMessage(Component.literal("§cLa Queen's Blade se dissipe : elle refuse ta main."));
                    }
                    SkillEffects.apply(p, d); // stades et compétences : santé, dégâts, vitesse, armure
                    // Pas de markDirty : l'énergie est sauvegardée avec le flush périodique / la déconnexion.
                    if (Progression.regen(d, REGEN_INTERVAL_TICKS / 20f)) syncProgress(p);
                }
            }
            if (++saveTicks >= AUTOSAVE_INTERVAL_TICKS) {
                saveTicks = 0;
                // Énergie : on marque tous les Dragons en ligne pour que le flush les écrive.
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    if (store.get(p.getUUID()).isDragon()) store.markDirty(p.getUUID());
                }
                store.flushDirty();
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onJoin(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            com.dragonqueen.infection.Infection.onDisconnect(handler.getPlayer().getUUID());
            com.dragonqueen.flight.Flight.onDisconnect(handler.getPlayer().getUUID());
            com.dragonqueen.dragon.DragonMount.onDisconnect(handler.getPlayer());
            com.dragonqueen.abilities.Abilities.onDisconnect(handler.getPlayer().getUUID());
            if (store != null) store.saveAndUnload(handler.getPlayer().getUUID());
        });

        // Changement de dimension : sauvegarde.
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
            if (store != null) store.saveNow(player.getUUID());
        });

        // XP de combat : le serveur seul décide.
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killed, source) -> {
            if (store == null || !(entity instanceof ServerPlayer player)) return;
            PlayerData d = store.get(player.getUUID());
            int xp = (int) Math.max(1, Math.min(MAX_XP_PER_KILL, killed.getMaxHealth()));
            if (d.infection > 0) {
                // Humain infecté : l'XP de combat fait progresser l'infection (stades 1 à 4 seulement).
                boolean up = Progression.addInfectionXp(d, xp);
                store.markDirty(player.getUUID());
                if (up) {
                    store.saveNow(player.getUUID());
                    pushState(player);
                    player.sendSystemMessage(Component.literal("§5Le Sang de Dragon se renforce : stade §d" + d.infection));
                }
                return;
            }
            if (!d.isDragon()) return;
            gainXp(player, xp);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                DragonQueenCommand.register(dispatcher));
    }

    private void onJoin(ServerPlayer player) {
        if (store == null) return;
        PlayerData data = store.get(player.getUUID());
        pushState(player);
        if (data.origin() == Origin.NONE) {
            ServerPlayNetworking.send(player, new ModPackets.OpenSelectionS2C());
        }
    }

    private void handleChoice(ServerPlayer player, int originId) {
        if (store == null) return;
        Origin wanted = Origin.fromId(originId);
        PlayerData data = store.get(player.getUUID());

        if (!wanted.isChoosable()) {
            LOGGER.warn("{} a envoyé une origine invalide ({})", player.getName().getString(), originId);
            return;
        }
        if (data.origin() != Origin.NONE) {
            LOGGER.warn("{} a tenté de changer d'origine alors qu'elle est déjà définie", player.getName().getString());
            pushState(player);
            return;
        }

        data.setOrigin(wanted);
        Progression.onOriginChanged(data);
        store.markDirty(player.getUUID());
        store.saveNow(player.getUUID());
        pushState(player);
        LOGGER.info("{} a choisi l'origine {}", player.getName().getString(), wanted.key());
    }

    private static final float TELEPORT_COST = 25f;
    private static final long TELEPORT_COOLDOWN_MS = 2000;
    private final java.util.Map<java.util.UUID, Long> lastTeleport = new java.util.HashMap<>();

    /** Pouvoirs : tout est vérifié ici (Dragon, stade, énergie, délai). 1 = Téléportation. */
    private void handlePower(ServerPlayer p, int powerId) {
        if (store == null) return;
        if (powerId == 2) {
            com.dragonqueen.infection.Infection.propose(p);
            return;
        }
        if (powerId >= 3) {
            com.dragonqueen.abilities.Abilities.use(p, store.get(p.getUUID()), powerId);
            return;
        }
        if (powerId != 1) return;
        PlayerData d = store.get(p.getUUID());
        if (!d.isDragon() || d.stage < 2 || !(p.level() instanceof ServerLevel sl)) return;
        long now = System.currentTimeMillis();
        Long last = lastTeleport.get(p.getUUID());
        if (last != null && now - last < TELEPORT_COOLDOWN_MS) return;
        if (!Progression.tryConsumeEnergy(d, TELEPORT_COST)) {
            p.sendSystemMessage(Component.literal("§cPas assez d'énergie draconique (" + (int) TELEPORT_COST + " requis)."));
            return;
        }
        lastTeleport.put(p.getUUID(), now);
        double range = (d.stage >= 4 ? 24.0 : 16.0) + 4.0 * Skills.level(d, "teleport");
        net.minecraft.world.phys.HitResult hit = p.pick(range, 1.0f, false);
        net.minecraft.world.phys.Vec3 target = hit.getLocation();
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            target = target.subtract(p.getLookAngle().scale(0.7)); // on s'arrête devant le mur
        }
        sl.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1.0, p.getZ(), 40, 0.4, 0.8, 0.4, 0.3);
        p.teleportTo(target.x, target.y, target.z);
        sl.sendParticles(ParticleTypes.PORTAL, target.x, target.y + 1.0, target.z, 40, 0.4, 0.8, 0.4, 0.3);
        com.dragonqueen.abilities.Abilities.notifyUse(p, 1, TELEPORT_COOLDOWN_MS);
        syncProgress(p);
    }

    /** Achat d'un niveau de compétence : toutes les règles sont vérifiées ici, jamais côté client. */
    private void handleBuy(ServerPlayer player, String id) {
        if (store == null) return;
        PlayerData d = store.get(player.getUUID());
        String error = Skills.tryBuy(d, id);
        if (error != null) {
            player.sendSystemMessage(Component.literal("§cCompétence refusée : " + error));
            pushState(player); // resynchronise un client désynchronisé
            return;
        }
        store.markDirty(player.getUUID());
        store.saveNow(player.getUUID()); // déblocage de compétence : sauvegarde immédiate
        Skills.Skill s = Skills.get(id);
        player.sendSystemMessage(Component.literal("§5Compétence améliorée : §d" + s.name()
                + " §5(niv. " + Skills.level(d, id) + "/" + s.maxLevel() + ")"));
        pushState(player);
    }

    private void handleReset(ServerPlayer player) {
        if (store == null) return;
        PlayerData d = store.get(player.getUUID());
        if (!d.isDragon()) return;
        int refund = Skills.reset(d);
        store.markDirty(player.getUUID());
        store.saveNow(player.getUUID());
        player.sendSystemMessage(Component.literal("§5Arbre réinitialisé : §d" + refund + " point(s) rendus."));
        pushState(player);
    }

    /** Donne de l'XP, prévient le joueur, sauvegarde si niveau/stade gagné, synchronise. */
    public static void gainXp(ServerPlayer player, long amount) {
        PlayerData d = store.get(player.getUUID());
        Progression.Result r = Progression.addXp(d, amount);
        if (r.levelsGained() > 0 || r.stagesGained() > 0) {
            store.markDirty(player.getUUID());
            store.saveNow(player.getUUID()); // changement de niveau / stade : sauvegarde immédiate
            if (r.stagesGained() > 0) {
                player.sendSystemMessage(Component.literal("§5Évolution : §d" + Progression.stageName(d.stage)));
                com.dragonqueen.abilities.Abilities.playEvolveEffect(player);
                com.dragonqueen.abilities.Abilities.grantBlade(player, d, false);
            } else {
                player.sendSystemMessage(Component.literal("§5Niveau §d" + d.level));
            }
        } else {
            store.markDirty(player.getUUID());
        }
        syncProgress(player);
    }

    /** Envoie origine + progression. À appeler après toute modification (commandes admin comprises). */
    public static void pushState(ServerPlayer player) {
        PlayerData d = store.get(player.getUUID());
        SkillEffects.apply(player, d);
        ServerPlayNetworking.send(player, new ModPackets.SyncOriginS2C(d.origin().id()));
        ServerPlayNetworking.send(player, new ModPackets.SyncSkillsS2C(new java.util.HashMap<>(d.skills)));
        syncProgress(player);
    }

    public static void syncProgress(ServerPlayer player) {
        PlayerData d = store.get(player.getUUID());
        ServerPlayNetworking.send(player, new ModPackets.SyncProgressS2C(
                d.stage, d.level, d.xp, Progression.xpForNext(d.level), d.skillPoints,
                d.energy, Progression.maxEnergy(d)));
    }
}
