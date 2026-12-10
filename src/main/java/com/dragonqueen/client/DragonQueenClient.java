package com.dragonqueen.client;

import com.dragonqueen.data.Origin;
import com.dragonqueen.network.ModPackets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class DragonQueenClient implements ClientModInitializer {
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

        ClientPlayNetworking.registerGlobalReceiver(ModPackets.OpenSelectionS2C.TYPE, (payload, context) ->
                Minecraft.getInstance().execute(() ->
                        Minecraft.getInstance().gui.setScreen(new OriginSelectionScreen())));

        // À la déconnexion, on efface l'état affiché pour ne pas le montrer dans un autre monde.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientOriginState.set(Origin.NONE);
            ClientProgressState.reset();
        });

        // API HUD de Fabric (non vérifiée pour 26.3 : si elle diffère, c'est ici qu'il faut corriger).
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("dragonqueen", "dragon_hud"), DragonHud::render);
    }
}
