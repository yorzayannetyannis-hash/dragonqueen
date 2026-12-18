package com.dragonqueen.client;

import com.dragonqueen.data.Origin;
import com.dragonqueen.network.ModPackets;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import com.dragonqueen.client.render.ClientCastState;
import com.dragonqueen.client.render.ClientStageState;
import com.dragonqueen.client.render.DragonPartsLayer;
import com.dragonqueen.client.render.DragonPartsModel;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;

import com.dragonqueen.client.render.PersonalDragonModel;
import com.dragonqueen.client.render.PersonalDragonRenderer;
import com.dragonqueen.dragon.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;

import java.util.HashMap;

public class DragonQueenClient implements ClientModInitializer {
    /** Catégorie « Dragon Queen » dans Options > Commandes (nom défini dans les fichiers de langue). */
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("dragonqueen", "main"));

    /**
     * Seule la touche H est enregistrée pour l'instant : les autres touches (pouvoirs, lame,
     * dragon...) seront ajoutées avec les fonctions qu'elles déclenchent, pour ne pas avoir
     * de touches qui ne font rien.
     */
    private static KeyMapping openTree;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ModPackets.SyncOriginS2C.TYPE, (payload, context) ->
                ClientOriginState.set(Origin.fromId(payload.originId())));

        ClientPlayNetworking.registerGlobalReceiver(ModPackets.SyncProgressS2C.TYPE, (payload, context) -> {
            ClientProgressState.stage = payload.stage();
            ClientProgressState.level = payload.level();
            ClientProgressState.xp = payload.xp();
            ClientProgressState.xpNeeded = payload.xpNeeded();
            ClientProgressState.skillPoints = payload.skillPoints();
            ClientProgressState.energy = payload.energy();
            ClientProgressState.maxEnergy = payload.maxEnergy();
        });

        ClientPlayNetworking.registerGlobalReceiver(ModPackets.SyncSkillsS2C.TYPE, (payload, context) ->
                ClientSkillState.levels = new HashMap<>(payload.levels()));

        ClientPlayNetworking.registerGlobalReceiver(ModPackets.SyncStagesS2C.TYPE, (payload, context) ->
                ClientStageState.set(payload.stages()));

        // Modèle 3D : une définition de couche par stade, puis la couche sur le rendu des joueurs.
        for (int stage = 1; stage <= 5; stage++) {
            final int st = stage;
            if (st == 5) {
                ModelLayerRegistry.registerModelLayer(DragonPartsModel.layer(st), com.dragonqueen.client.render.QueenModel::createLayer);
            } else {
                ModelLayerRegistry.registerModelLayer(DragonPartsModel.layer(st), () -> DragonPartsModel.createLayer(st));
            }
        }
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?> avatar) {
                helper.register(new DragonPartsLayer((net.minecraft.client.renderer.entity.RenderLayerParent) avatar,
                        context.getModelSet()));
            }
        });

        // Dragon personnel : modèle, rendu et état affiché au HUD.
        ModelLayerRegistry.registerModelLayer(PersonalDragonModel.LAYER, PersonalDragonModel::createLayer);
        EntityRenderers.register(ModEntities.PERSONAL_DRAGON, PersonalDragonRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(ModPackets.DragonStatusS2C.TYPE, (payload, context) -> {
            ClientDragonState.hp = payload.hp();
            ClientDragonState.maxHp = payload.maxHp();
            ClientDragonState.stamina = payload.stamina();
            ClientDragonState.maxStamina = payload.maxStamina();
            ClientDragonState.mounted = payload.mounted();
        });
        // Touches du cavalier envoyées au serveur pendant qu'on est en selle (avant/arrière/côtés, Espace, Ctrl).
        final int[] lastBits = {0};
        final int[] sendTick = {0};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.player.getVehicle() == null || ClientOriginState.get() != Origin.DRAGON) {
                lastBits[0] = 0;
                return;
            }
            var o = client.options;
            int bits = (o.keyUp.isDown() ? 1 : 0) | (o.keyDown.isDown() ? 2 : 0) | (o.keyLeft.isDown() ? 4 : 0)
                    | (o.keyRight.isDown() ? 8 : 0) | (o.keyJump.isDown() ? 16 : 0) | (o.keySprint.isDown() ? 32 : 0);
            if (bits != lastBits[0] || ++sendTick[0] >= 10) {
                sendTick[0] = 0;
                lastBits[0] = bits;
                ClientPlayNetworking.send(new ModPackets.MountInputC2S(bits));
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(ModPackets.CooldownS2C.TYPE, (payload, context) ->
                ClientCooldownState.start(payload.powerId(), payload.ms()));
        ClientPlayNetworking.registerGlobalReceiver(ModPackets.CastS2C.TYPE, (payload, context) ->
                Minecraft.getInstance().execute(() -> {
                    var level = Minecraft.getInstance().level;
                    if (level == null) return;
                    var pl = level.getPlayerByUUID(payload.player());
                    if (pl != null) ClientCastState.start(pl.getId(), payload.powerId());
                }));

        ClientPlayNetworking.registerGlobalReceiver(ModPackets.OpenSelectionS2C.TYPE, (payload, context) ->
                Minecraft.getInstance().execute(() ->
                        Minecraft.getInstance().gui.setScreen(new OriginSelectionScreen())));

        // À la déconnexion, on efface l'état affiché pour ne pas le montrer dans un autre monde.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientOriginState.set(Origin.NONE);
            ClientProgressState.reset();
            ClientSkillState.reset();
            ClientStageState.reset();
            ClientCooldownState.reset();
            ClientDragonState.reset();
            ClientCastState.reset();
        });

        // Touche H : ouvrir l'arbre de compétences (Dragons de naissance uniquement).
        openTree = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.dragonqueen.open_tree", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, CATEGORY));
        // Une touche par pouvoir (lettre définie dans PowerInfo ; reconfigurable dans Options > Commandes).
        final var powers = com.dragonqueen.abilities.PowerInfo.ALL;
        final KeyMapping[] powerKeys = new KeyMapping[powers.length];
        for (int i = 0; i < powers.length; i++) {
            powerKeys[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                    "key.dragonqueen.power_" + powers[i].id(), InputConstants.Type.KEYBOARD,
                    (int) powers[i].key().charAt(0), CATEGORY));
        }
        final boolean[] holding = new boolean[powers.length];
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (int i = 0; i < powers.length; i++) {
                if (powers[i].id() == 10) {
                    // Lame chargée : appui = début de charge, relâchement = libération (le serveur mesure la durée).
                    while (powerKeys[i].consumeClick()) { }
                    boolean down = powerKeys[i].isDown() && ClientOriginState.get() == Origin.DRAGON
                            && ClientProgressState.stage >= powers[i].minStage();
                    if (down && !holding[i]) ClientPlayNetworking.send(new ModPackets.UsePowerC2S(10));
                    if (!down && holding[i]) ClientPlayNetworking.send(new ModPackets.UsePowerC2S(11));
                    holding[i] = down;
                    continue;
                }
                while (powerKeys[i].consumeClick()) {
                    if (ClientOriginState.get() == Origin.DRAGON && ClientProgressState.stage >= powers[i].minStage()) {
                        ClientPlayNetworking.send(new ModPackets.UsePowerC2S(powers[i].id()));
                    }
                }
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openTree.consumeClick()) {
                if (ClientOriginState.get() == Origin.DRAGON) {
                    client.gui.setScreen(new SkillTreeScreen());
                }
            }
        });

        // API HUD de Fabric.
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("dragonqueen", "dragon_hud"), DragonHud::render);
    }
}
