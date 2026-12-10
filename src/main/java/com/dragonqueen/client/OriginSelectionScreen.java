package com.dragonqueen.client;

import com.dragonqueen.data.Origin;
import com.dragonqueen.network.ModPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Écran de choix d'origine : noir profond, violet royal, discret filet rouge sombre.
 * Aucune texture externe (tout est dessiné avec des rectangles) : rien à référencer.
 * ATTENTION (non compilé) : la signature de render() / GuiGraphics peut avoir changé
 * dans 26.x ; c'est le point le plus probable à corriger.
 */
public class OriginSelectionScreen extends Screen {
    private static final int BLACK = 0xFF0A0610;
    private static final int PANEL = 0xFF140A22;
    private static final int PURPLE = 0xFF8A2BE2;
    private static final int DARK_RED = 0xFF5A0F1E;
    private static final int TEXT = 0xFFE9D8FF;

    public OriginSelectionScreen() {
        super(Component.translatable("dragonqueen.origin.title"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2;
        addRenderableWidget(Button.builder(Component.translatable("dragonqueen.origin.human"),
                        b -> choose(Origin.HUMAN))
                .bounds(cx - 160, y - 10, 150, 24).build());
        addRenderableWidget(Button.builder(Component.translatable("dragonqueen.origin.dragon"),
                        b -> choose(Origin.DRAGON))
                .bounds(cx + 10, y - 10, 150, 24).build());
    }

    private void choose(Origin origin) {
        ClientPlayNetworking.send(new ModPackets.ChooseOriginC2S(origin.id()));
        // Le serveur répond avec SyncOriginS2C ; on ferme l'écran dès l'envoi.
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, BLACK);
        int cx = this.width / 2;
        int top = this.height / 2 - 80;
        g.fill(cx - 190, top, cx + 190, top + 170, PANEL);
        g.fill(cx - 190, top, cx + 190, top + 2, PURPLE);
        g.fill(cx - 190, top + 168, cx + 190, top + 170, PURPLE);
        g.fill(cx - 60, top + 22, cx + 60, top + 23, DARK_RED); // accent rouge très discret

        g.centeredText(this.font, this.title, cx, top + 10, TEXT);
        g.centeredText(this.font, Component.translatable("dragonqueen.origin.human.desc"), cx - 85, top + 100, TEXT);
        g.centeredText(this.font, Component.translatable("dragonqueen.origin.dragon.desc"), cx + 85, top + 100, TEXT);
        g.centeredText(this.font, Component.translatable("dragonqueen.origin.confirm_hint"), cx, top + 150, PURPLE);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    /** Le joueur ne doit pas pouvoir fermer l'écran sans choisir (Échap ignoré). */
    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
