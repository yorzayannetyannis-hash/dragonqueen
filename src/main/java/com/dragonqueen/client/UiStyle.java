package com.dragonqueen.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Style visuel commun de Dragon Queen : noir profond, violet royal, rouge sombre en accent,
 * or seulement pour les petits ornements. Tout est dessiné avec des rectangles (aucune texture),
 * ce qui garde le mod léger et évite toute ressource manquante.
 */
final class UiStyle {
    static final int BLACK = 0xFF0A0610;
    static final int PURPLE = 0xFF8A2BE2;
    static final int PURPLE_DIM = 0xFF3A1566;
    static final int PURPLE_LIGHT = 0xFFC77DFF;
    static final int RED_DARK = 0xFF5A0F1E;
    static final int RED_LIGHT = 0xFFB02A44;
    static final int GOLD = 0xFFD4AF37;
    static final int WHITE = 0xFFFFFFFF;
    static final int SOFT = 0xFFE9D8FF;
    static final int GREY = 0xFF8A7F99;

    private UiStyle() {}

    static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 0xFF) + ((((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t));
        int gr = (int) (((a >> 8) & 0xFF) + ((((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t));
        int bl = (int) ((a & 0xFF) + (((b & 0xFF) - (a & 0xFF)) * t));
        return 0xFF000000 | (r << 16) | (gr << 8) | bl;
    }

    /** Dégradé vertical par bandes (2 à 4 px de haut). */
    static void gradient(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int top, int bottom) {
        int h = y2 - y1;
        if (h <= 0 || x2 <= x1) return;
        int step = h > 120 ? 4 : 2;
        for (int y = y1; y < y2; y += step) {
            g.fill(x1, y, x2, Math.min(y + step, y2), lerp(top, bottom, (y - y1) / (float) h));
        }
    }

    /** Cadre principal : bordure violette, liseré noir, liseré violet sombre, fond dégradé, 4 coins dorés. */
    static void panel(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
        g.fill(x1, y1, x2, y2, PURPLE);
        g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, BLACK);
        g.fill(x1 + 2, y1 + 2, x2 - 2, y2 - 2, PURPLE_DIM);
        gradient(g, x1 + 3, y1 + 3, x2 - 3, y2 - 3, 0xFF1D0F33, 0xFF0B0716);
        g.fill(x1, y1, x1 + 4, y1 + 4, GOLD);
        g.fill(x2 - 4, y1, x2, y1 + 4, GOLD);
        g.fill(x1, y2 - 4, x1 + 4, y2, GOLD);
        g.fill(x2 - 4, y2 - 4, x2, y2, GOLD);
        g.fill(x1 + 1, y1 + 1, x1 + 3, y1 + 3, BLACK);
        g.fill(x2 - 3, y1 + 1, x2 - 1, y1 + 3, BLACK);
        g.fill(x1 + 1, y2 - 3, x1 + 3, y2 - 1, BLACK);
        g.fill(x2 - 3, y2 - 3, x2 - 1, y2 - 1, BLACK);
    }

    /** Zone en retrait (colonnes, panneaux de détails) : fin cadre violet sombre + dégradé. */
    static void inset(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
        g.fill(x1, y1, x2, y2, PURPLE_DIM);
        gradient(g, x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xFF241338, 0xFF140A22);
    }

    /** Titre souligné d'un filet rouge sombre et d'un point doré central. */
    static void titleRule(GuiGraphicsExtractor g, int cx, int y, int halfWidth) {
        g.fill(cx - halfWidth, y, cx + halfWidth, y + 1, RED_DARK);
        g.fill(cx - 2, y - 1, cx + 2, y + 2, GOLD);
    }

    /**
     * Barre de ressource : fond sombre, remplissage en dégradé horizontal, graduations tous les 10 %,
     * reflet clair sur le haut.
     */
    static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, float ratio, int left, int right) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, PURPLE_DIM);
        g.fill(x, y, x + w, y + h, 0xFF120A20);
        int fill = (int) (w * Math.max(0f, Math.min(1f, ratio)));
        for (int i = 0; i < fill; i += 2) {
            g.fill(x + i, y, x + Math.min(i + 2, fill), y + h, lerp(left, right, i / (float) Math.max(1, w)));
        }
        if (fill > 0 && h >= 4) g.fill(x, y, x + fill, y + 1, 0x55FFFFFF);
        for (int k = 1; k < 10; k++) {
            int tx = x + w * k / 10;
            g.fill(tx, y, tx + 1, y + h, 0x66000000);
        }
    }

    /** Losange plein de rayon r (en pixels), centré en (cx, cy) : icônes et jauges de stade. */
    static void diamond(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = r - Math.abs(dy);
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    /** Losange avec contour sombre et reflet : plus lisible qu'un simple aplat. */
    static void gem(GuiGraphicsExtractor g, int cx, int cy, int r, int color, int shine) {
        diamond(g, cx, cy, r + 1, BLACK);
        diamond(g, cx, cy, r, color);
        g.fill(cx - 1, cy - r + 1, cx, cy - r + 2, shine);
    }
}
