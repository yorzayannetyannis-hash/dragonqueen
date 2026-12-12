package com.dragonqueen.client;

import com.dragonqueen.data.Origin;
import com.dragonqueen.network.ModPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Écran de choix d'origine : deux colonnes séparées (HUMAIN / DRAGON), chacune avec
 * son bouton et 3 courtes lignes de texte, sur fond sombre pour une lecture facile.
 * Aucune texture externe : tout est dessiné avec des rectangles.
 */
public class OriginSelectionScreen extends Screen {
    private static final int BLACK = 0xFF0A0610;
    private static final int PANEL = 0xFF140A22;
    private static final int COLUMN = 0xFF211238;
    private static final int PURPLE = 0xFF8A2BE2;
    private static final int DARK_RED = 0xFF5A0F1E;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SOFT = 0xFFE9D8FF;
    private static final int GOLD = 0xFFD4AF37;

    private static final int PANEL_W = 400;
    private static final int PANEL_H = 160;
    private static final int COL_W = 180;

    public OriginSelectionScreen() {
        super(Component.translatable("dragonqueen.origin.title"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - PANEL_H / 2;
        addRenderableWidget(Button.builder(Component.translatable("dragonqueen.origin.human"),
                        b -> choose(Origin.HUMAN))
                .bounds(cx - 100 - 80, top + 38, 160, 24).build());
        addRenderableWidget(Button.builder(Component.translatable("dragonqueen.origin.dragon"),
                        b -> choose(Origin.DRAGON))
                .bounds(cx + 100 - 80, top + 38, 160, 24).build());
    }

    private void choose(Origin origin) {
        ClientPlayNetworking.send(new ModPackets.ChooseOriginC2S(origin.id()));
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, BLACK);
        int cx = this.width / 2;
        int top = this.height / 2 - PANEL_H / 2;

        g.fill(cx - PANEL_W / 2, top, cx + PANEL_W / 2, top + PANEL_H, PANEL);
        g.fill(cx - PANEL_W / 2, top, cx + PANEL_W / 2, top + 2, PURPLE);
        g.fill(cx - PANEL_W / 2, top + PANEL_H - 2, cx + PANEL_W / 2, top + PANEL_H, PURPLE);
        g.centeredText(this.font, this.title, cx, top + 10, WHITE);
        g.fill(cx - 60, top + 24, cx + 60, top + 25, DARK_RED);

        column(g, cx - 100, top, "human");
        column(g, cx + 100, top, "dragon");

        g.centeredText(this.font, Component.translatable("dragonqueen.origin.confirm_hint"),
                cx, top + PANEL_H - 16, GOLD);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void column(GuiGraphicsExtractor g, int center, int top, String key) {
        g.fill(center - COL_W / 2, top + 32, center + COL_W / 2, top + PANEL_H - 24, COLUMN);
        g.centeredText(this.font, Component.translatable("dragonqueen.origin." + key + ".l1"), center, top + 72, WHITE);
        g.centeredText(this.font, Component.translatable("dragonqueen.origin." + key + ".l2"), center, top + 86, SOFT);
        g.centeredText(this.font, Component.translatable("dragonqueen.origin." + key + ".l3"), center, top + 100, SOFT);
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
