package com.dragonqueen.client;

import com.dragonqueen.data.Origin;
import com.dragonqueen.progression.Progression;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * HUD noir / violet (accent rouge sombre discret), une ligne par information, sans
 * chevauchement. Dessiné uniquement avec des rectangles. Dragons de naissance seulement.
 */
public final class DragonHud {
    private static final int BLACK = 0xE60A0610;
    private static final int PURPLE = 0xFF8A2BE2;
    private static final int PURPLE_DARK = 0xFF3A1566;
    private static final int DARK_RED = 0xFF5A0F1E;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SOFT = 0xFFE9D8FF;
    private static final int GOLD = 0xFFD4AF37;

    private DragonHud() {}

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (ClientOriginState.get() != Origin.DRAGON) return;
        Minecraft mc = Minecraft.getInstance();

        int x = 8, y = 8, w = 150;
        boolean hasPoints = ClientProgressState.skillPoints > 0;
        int h = hasPoints ? 74 : 62;

        g.fill(x - 4, y - 4, x + w + 4, y + h, BLACK);
        g.fill(x - 4, y - 4, x + w + 4, y - 3, PURPLE);
        g.fill(x - 4, y + h - 1, x + w + 4, y + h, DARK_RED);

        // Ligne 1 : stade. Ligne 2 : niveau.
        g.text(mc.font, Component.literal(Progression.stageName(ClientProgressState.stage)), x, y, WHITE, true);
        g.text(mc.font, Component.literal("Niveau " + ClientProgressState.level), x, y + 11, SOFT, true);

        // Barre d'énergie + libellé en dessous
        float maxE = Math.max(1f, ClientProgressState.maxEnergy);
        int eFill = (int) (w * Math.min(1f, ClientProgressState.energy / maxE));
        g.fill(x, y + 24, x + w, y + 32, PURPLE_DARK);
        g.fill(x, y + 24, x + eFill, y + 32, PURPLE);
        g.text(mc.font, Component.literal("Énergie : " + Math.round(ClientProgressState.energy)
                + " / " + Math.round(maxE)), x, y + 35, WHITE, true);

        // Barre d'XP + libellé
        int needed = Math.max(1, ClientProgressState.xpNeeded);
        int xFill = (int) (w * Math.min(1f, ClientProgressState.xp / (float) needed));
        g.fill(x, y + 47, x + w, y + 50, PURPLE_DARK);
        g.fill(x, y + 47, x + xFill, y + 50, DARK_RED);
        g.text(mc.font, Component.literal("XP : " + ClientProgressState.xp + " / " + needed),
                x, y + 52, SOFT, true);

        if (hasPoints) {
            g.text(mc.font, Component.literal("Points : " + ClientProgressState.skillPoints + "  (touche H)"),
                    x, y + 63, GOLD, true);
        }
    }
}
