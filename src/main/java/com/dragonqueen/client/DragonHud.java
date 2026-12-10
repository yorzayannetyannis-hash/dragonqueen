package com.dragonqueen.client;

import com.dragonqueen.data.Origin;
import com.dragonqueen.progression.Progression;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * HUD noir / violet (accent rouge sombre discret). Dessiné uniquement avec des rectangles :
 * aucune texture à référencer. Visible seulement pour un Dragon de naissance.
 * ATTENTION (non compilé) : API de rendu du HUD à vérifier (voir DragonQueenClient).
 */
public final class DragonHud {
    private static final int BLACK = 0xE00A0610;
    private static final int PURPLE = 0xFF8A2BE2;
    private static final int PURPLE_DARK = 0xFF3A1566;
    private static final int DARK_RED = 0xFF5A0F1E;
    private static final int TEXT = 0xFFE9D8FF;

    private DragonHud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        if (ClientOriginState.get() != Origin.DRAGON) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;

        int x = 8, y = 8, w = 130;

        g.fill(x - 4, y - 4, x + w + 4, y + 44, BLACK);
        g.fill(x - 4, y - 4, x + w + 4, y - 3, PURPLE);
        g.fill(x - 4, y + 43, x + w + 4, y + 44, DARK_RED);

        g.drawString(mc.font, Component.literal(Progression.stageName(ClientProgressState.stage)), x, y, TEXT, false);
        g.drawString(mc.font, Component.literal("Niv. " + ClientProgressState.level), x + w - 40, y, PURPLE, false);

        // Énergie draconique
        float maxE = Math.max(1f, ClientProgressState.maxEnergy);
        int eFill = (int) (w * Math.min(1f, ClientProgressState.energy / maxE));
        g.fill(x, y + 12, x + w, y + 20, PURPLE_DARK);
        g.fill(x, y + 12, x + eFill, y + 20, PURPLE);
        g.drawString(mc.font, Component.literal("Énergie " + Math.round(ClientProgressState.energy) + "/" + Math.round(maxE)),
                x, y + 22, TEXT, false);

        // XP
        int needed = Math.max(1, ClientProgressState.xpNeeded);
        int xFill = (int) (w * Math.min(1f, ClientProgressState.xp / (float) needed));
        g.fill(x, y + 34, x + w, y + 36, PURPLE_DARK);
        g.fill(x, y + 34, x + xFill, y + 36, DARK_RED);

        if (ClientProgressState.skillPoints > 0) {
            g.drawString(mc.font, Component.literal("Points : " + ClientProgressState.skillPoints),
                    x + w - 60, y + 22, 0xFFD4AF37, false); // or : détail exceptionnel
        }
    }
}
