package com.dragonqueen.client;

import com.dragonqueen.data.Origin;
import com.dragonqueen.progression.Progression;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * HUD des Dragons de naissance, en haut à gauche : cadre royal, stade en titre, niveau,
 * barre d'énergie violette, barre d'XP à accent rouge sombre, points de compétence en or.
 * Une information par ligne, sans chevauchement.
 */
public final class DragonHud {
    private DragonHud() {}

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (ClientOriginState.get() != Origin.DRAGON) return;
        Minecraft mc = Minecraft.getInstance();

        int x = 12, y = 12, w = 150;
        boolean hasPoints = ClientProgressState.skillPoints > 0;
        int h = hasPoints ? 80 : 68;

        UiStyle.panel(g, x - 8, y - 8, x + w + 8, y + h);

        // Titre : stade, soulignement rouge sombre / point doré
        g.text(mc.font, Component.literal(Progression.stageName(ClientProgressState.stage)),
                x, y - 2, UiStyle.WHITE, true);
        UiStyle.titleRule(g, x + w / 2, y + 9, w / 2);
        g.text(mc.font, Component.literal("Niveau " + ClientProgressState.level), x, y + 13, UiStyle.SOFT, true);

        // Énergie draconique
        float maxE = Math.max(1f, ClientProgressState.maxEnergy);
        UiStyle.bar(g, x, y + 26, w, 8, ClientProgressState.energy / maxE, 0xFF5B1FA8, UiStyle.PURPLE_LIGHT);
        g.text(mc.font, Component.literal("Énergie : " + Math.round(ClientProgressState.energy)
                + " / " + Math.round(maxE)), x, y + 37, UiStyle.WHITE, true);

        // Expérience (accent rouge sombre)
        int needed = Math.max(1, ClientProgressState.xpNeeded);
        UiStyle.bar(g, x, y + 50, w, 4, ClientProgressState.xp / (float) needed, UiStyle.RED_DARK, UiStyle.RED_LIGHT);
        g.text(mc.font, Component.literal("XP : " + ClientProgressState.xp + " / " + needed),
                x, y + 56, UiStyle.SOFT, true);

        if (hasPoints) {
            g.text(mc.font, Component.literal("Points : " + ClientProgressState.skillPoints + "   [H]"),
                    x, y + 67, UiStyle.GOLD, true);
        }
    }
}
