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

    /** Emplacement de pouvoir : touche, symbole, coût. Grisé si le stade ou l'énergie manque. */
    private static void powerSlot(GuiGraphicsExtractor g, Minecraft mc, com.dragonqueen.abilities.PowerInfo.Power pw,
                                  int slotX, int slotY, int accent) {
        boolean unlocked = ClientProgressState.stage >= pw.minStage();
        boolean ready = unlocked && ClientProgressState.energy >= pw.cost();
        UiStyle.panel(g, slotX, slotY, slotX + 24, slotY + 24);
        int c = ready ? accent : UiStyle.GREY;
        // Illustration du pouvoir (grisée si le stade ou l'énergie manque).
        PowerIcons.draw(g, pw.id(), slotX + 4, slotY + 4, 1, !ready);
        long cd = ClientCooldownState.remaining(pw.id());
        if (cd > 0) {
            // Recharge : voile sombre qui descend, secondes restantes au centre.
            float ratio = Math.min(1f, cd / (float) pw.cooldownMs());
            int h = Math.round(20 * ratio);
            g.fill(slotX + 2, slotY + 2, slotX + 22, slotY + 2 + h, 0xB0000000);
            String sec = cd >= 10000 ? String.valueOf(cd / 1000) : String.format("%.1f", cd / 1000.0);
            g.text(mc.font, Component.literal(sec), slotX + 12 - mc.font.width(sec) / 2, slotY + 8, UiStyle.WHITE, true);
        }
        g.text(mc.font, Component.literal(pw.key()), slotX + 2, slotY + 2, unlocked ? UiStyle.GOLD : UiStyle.GREY, true);
        String cost = unlocked ? String.valueOf(Math.round(pw.cost())) : "St." + pw.minStage();
        g.text(mc.font, Component.literal(cost), slotX + 12 - mc.font.width(cost) / 2, slotY + 26, c, true);
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (ClientOriginState.get() != Origin.DRAGON) return;
        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        // Pouvoirs : trois colonnes sur le bord droit de l'écran.
        int[] accents = {UiStyle.PURPLE_LIGHT, UiStyle.PURPLE, UiStyle.RED_LIGHT, UiStyle.SOFT};
        var powers = com.dragonqueen.abilities.PowerInfo.ALL;
        int rows = (powers.length + 2) / 3;
        int top = Math.max(12, sh / 2 - rows * 18);
        for (int i = 0; i < powers.length; i++) {
            int col = i / rows, row = i % rows;
            powerSlot(g, mc, powers[i], sw - 34 - col * 30, top + row * 37, accents[i % accents.length]);
        }

        if (ClientDragonState.maxHp > 0f) {
            // Dragon personnel : vie et endurance sous le panneau principal
            int dx = 12, dy = 104, dw = 150;
            UiStyle.panel(g, dx - 8, dy - 8, dx + dw + 8, dy + 44);
            g.text(mc.font, Component.literal(ClientDragonState.mounted ? "Dragon (en selle)" : "Dragon"),
                    dx, dy - 2, UiStyle.WHITE, true);
            UiStyle.bar(g, dx, dy + 11, dw, 6, ClientDragonState.hp / Math.max(1f, ClientDragonState.maxHp),
                    UiStyle.RED_DARK, UiStyle.RED_LIGHT);
            UiStyle.bar(g, dx, dy + 24, dw, 6, ClientDragonState.stamina / Math.max(1f, ClientDragonState.maxStamina),
                    0xFF5B1FA8, UiStyle.PURPLE_LIGHT);
            g.text(mc.font, Component.literal("Vie " + Math.round(ClientDragonState.hp) + "   Endurance "
                    + Math.round(ClientDragonState.stamina)), dx, dy + 33, UiStyle.SOFT, true);
        }

        int x = 12, y = 12, w = 150;
        boolean hasPoints = ClientProgressState.skillPoints > 0;
        int h = hasPoints ? 80 : 68;

        UiStyle.panel(g, x - 8, y - 8, x + w + 8, y + h);

        // Pastilles de stade : 5 gemmes, allumées jusqu'au stade actuel (la 5e est dorée).
        for (int i = 1; i <= 5; i++) {
            int gx = x + w - (5 - i) * 11 - 4;
            boolean on = i <= ClientProgressState.stage;
            UiStyle.gem(g, gx, y + 17, 3, on ? (i == 5 ? UiStyle.GOLD : UiStyle.PURPLE) : UiStyle.PURPLE_DIM,
                    on ? UiStyle.WHITE : UiStyle.GREY);
        }

        // Titre : stade, soulignement rouge sombre / point doré
        g.text(mc.font, Component.literal(Progression.stageName(ClientProgressState.stage)),
                x, y - 2, UiStyle.WHITE, true);
        UiStyle.titleRule(g, x + w / 2, y + 9, w / 2);
        g.text(mc.font, Component.literal("Niveau " + ClientProgressState.level), x, y + 13, UiStyle.SOFT, true);

        // Énergie draconique
        float maxE = Math.max(1f, ClientProgressState.maxEnergy);
        UiStyle.gem(g, x + 4, y + 30, 4, UiStyle.PURPLE_LIGHT, UiStyle.WHITE);
        UiStyle.bar(g, x + 13, y + 26, w - 13, 8, ClientProgressState.energy / maxE, 0xFF5B1FA8, UiStyle.PURPLE_LIGHT);
        g.text(mc.font, Component.literal("Énergie : " + Math.round(ClientProgressState.energy)
                + " / " + Math.round(maxE)), x + 13, y + 37, UiStyle.WHITE, true);

        // Expérience (accent rouge sombre)
        int needed = Math.max(1, ClientProgressState.xpNeeded);
        UiStyle.gem(g, x + 4, y + 52, 3, UiStyle.RED_LIGHT, UiStyle.SOFT);
        UiStyle.bar(g, x + 13, y + 50, w - 13, 4, ClientProgressState.xp / (float) needed, UiStyle.RED_DARK, UiStyle.RED_LIGHT);
        g.text(mc.font, Component.literal("XP : " + ClientProgressState.xp + " / " + needed),
                x + 13, y + 56, UiStyle.SOFT, true);

        if (hasPoints) {
            g.text(mc.font, Component.literal("Points : " + ClientProgressState.skillPoints + "   [H]"),
                    x, y + 67, UiStyle.GOLD, true);
        }
    }
}
