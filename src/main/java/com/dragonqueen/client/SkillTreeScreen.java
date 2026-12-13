package com.dragonqueen.client;

import com.dragonqueen.network.ModPackets;
import com.dragonqueen.skills.SkillLayout;
import com.dragonqueen.skills.Skills;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Arbre de compétences en réseau (touche H) : carte déplaçable (glisser), zoom (molette),
 * nœuds de 6 raretés reliés par des lignes, mini-carte, détails à droite.
 * Le client n'envoie que des DEMANDES (acheter / réinitialiser) ; le serveur décide.
 * Tout est dessiné avec des rectangles : aucune texture à référencer.
 */
public class SkillTreeScreen extends Screen {
    private static final int BLACK = 0xFF0A0610;
    private static final int PANEL = 0xFF140A22;
    private static final int MAPBG = 0xFF0E0818;
    private static final int COLUMN = 0xFF211238;
    private static final int PURPLE = 0xFF8A2BE2;
    private static final int PURPLE_BRIGHT = 0xFFB066FF;
    private static final int DARK_RED = 0xFF5A0F1E;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SOFT = 0xFFE9D8FF;
    private static final int GOLD = 0xFFD4AF37;
    private static final int GREY = 0xFF8A7F99;
    private static final int REASON = 0xFFFF9A9A;

    private static final int DW = 132;          // largeur du panneau de détails
    private static final double MAP_RADIUS = 260; // demi-taille du monde affiché par la mini-carte
    private static final int MINI = 72;         // taille de la mini-carte

    private Skills.Skill selected;
    private double panX = 0, panY = 0;
    private double zoom = 0.6;
    private boolean dragging = false;
    private boolean resetArmed = false;
    private Button buyButton;
    private Button resetButton;

    // Zones calculées à chaque image
    private int pl, pt, pw, ph;       // panneau
    private int mx0, my0, mx1, my1;   // carte
    private int dx0;                  // x du panneau de détails

    public SkillTreeScreen() {
        super(Component.literal("Arbre de compétences"));
    }

    private void computeBounds() {
        pw = Math.min(this.width - 16, 560);
        ph = Math.min(this.height - 16, 320);
        pl = (this.width - pw) / 2;
        pt = (this.height - ph) / 2;
        dx0 = pl + pw - DW - 6;
        mx0 = pl + 6;
        my0 = pt + 24;
        mx1 = dx0 - 6;
        my1 = pt + ph - 6;
    }

    @Override
    protected void init() {
        computeBounds();
        // Zoom initial : tout le réseau tient dans la carte.
        double fit = Math.min(mx1 - mx0, my1 - my0) / (2 * 250.0);
        zoom = Math.max(0.35, Math.min(2.5, fit));

        buyButton = addRenderableWidget(Button.builder(Component.literal("Améliorer"), b -> {
            if (selected != null) ClientPlayNetworking.send(new ModPackets.BuySkillC2S(selected.id()));
        }).bounds(dx0, pt + ph - 52, DW, 20).build());

        // Boutons de navigation (en plus du glisser à la souris) : < ^ v > déplacent, O recentre, + - zoomement.
        int nb = my1 - 18, nx = mx0 + 4;
        addNav("<", nx, nb, () -> panX += 60);
        addNav("^", nx + 16, nb, () -> panY += 60);
        addNav("v", nx + 32, nb, () -> panY -= 60);
        addNav(">", nx + 48, nb, () -> panX -= 60);
        addNav("O", nx + 68, nb, () -> { panX = 0; panY = 0; });
        addNav("+", nx + 88, nb, () -> zoom = Math.min(2.5, zoom * 1.2));
        addNav("-", nx + 104, nb, () -> zoom = Math.max(0.35, zoom / 1.2));

        resetButton = addRenderableWidget(Button.builder(Component.literal("Réinitialiser"), b -> {
            if (!resetArmed) {
                resetArmed = true; // 1er clic : demande confirmation
            } else {
                ClientPlayNetworking.send(new ModPackets.ResetSkillsC2S());
                resetArmed = false;
            }
        }).bounds(dx0, pt + ph - 28, DW, 20).build());
    }

    private void addNav(String label, int x, int y, Runnable r) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            r.run();
            double limit = 420 * zoom;
            panX = Math.max(-limit, Math.min(limit, panX));
            panY = Math.max(-limit, Math.min(limit, panY));
        }).bounds(x, y, 14, 14).build());
    }

    // ------------------------------------------------------------------ état d'un nœud

    private enum State { OWNED, AVAILABLE, LOCKED, SOON }

    private static int levelOf(Skills.Skill s) {
        return ClientSkillState.levels.getOrDefault(s.id(), 0);
    }

    private String reasonFor(Skills.Skill s) {
        return Skills.blockReason(ClientProgressState.stage, ClientProgressState.level,
                ClientProgressState.skillPoints, ClientSkillState.levels, s);
    }

    private State stateOf(Skills.Skill s) {
        if (levelOf(s) > 0) return State.OWNED;
        if (!s.implemented()) return State.SOON;
        return reasonFor(s) == null ? State.AVAILABLE : State.LOCKED;
    }

    // ------------------------------------------------------------------ conversions

    private double centerX() {
        return (mx0 + mx1) / 2.0 + panX;
    }

    private double centerY() {
        return (my0 + my1) / 2.0 + panY;
    }

    private int sx(double wx) {
        return (int) Math.round(centerX() + wx * zoom);
    }

    private int sy(double wy) {
        return (int) Math.round(centerY() + wy * zoom);
    }

    private int halfOf(Skills.Skill s) {
        return Math.max(3, (int) Math.round(SkillLayout.rarity(s).radius * zoom));
    }

    private boolean inMap(double x, double y) {
        return x >= mx0 && x < mx1 && y >= my0 && y < my1;
    }

    private Skills.Skill hit(double x, double y) {
        Skills.Skill best = null;
        for (Skills.Skill s : Skills.all()) {
            SkillLayout.Pos p = SkillLayout.pos(s.id());
            int half = halfOf(s) + 2;
            if (Math.abs(x - sx(p.x())) <= half && Math.abs(y - sy(p.y())) <= half) best = s;
        }
        return best;
    }

    // ------------------------------------------------------------------ dessin

    /** Rectangle plein limité à une zone (remplace un « scissor » : pas de dépendance à une API de découpe). */
    private static void fillClip(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color,
                                 int cx0, int cy0, int cx1, int cy1) {
        int a = Math.max(x1, cx0), b = Math.max(y1, cy0), c = Math.min(x2, cx1), d = Math.min(y2, cy1);
        if (c > a && d > b) g.fill(a, b, c, d, color);
    }

    private void fillMap(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color) {
        fillClip(g, x1, y1, x2, y2, color, mx0, my0, mx1, my1);
    }

    private void line(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color, int thick) {
        int n = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (n == 0) return;
        for (int i = 0; i <= n; i++) {
            int x = x1 + (int) Math.round((x2 - x1) * (double) i / n);
            int y = y1 + (int) Math.round((y2 - y1) * (double) i / n);
            fillMap(g, x, y, x + thick, y + thick, color);
        }
    }

    private static int branchColor(Skills.Branch b) {
        return switch (b) {
            case PUISSANCE -> 0xFFB45CFF;
            case FLAMMES -> 0xFFD0455F;
            case MOBILITE -> 0xFF7F8CFF;
            case ROYAL -> 0xFFE3B8FF;
            case BLADE -> 0xFF9A3DEB;
            case DRAGON -> 0xFFA66BCF;
        };
    }

    private static int withAlpha(int rgb, int a) {
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private int edgeColor(Skills.Skill child) {
        int bc = branchColor(child.branch());
        if (levelOf(child) > 0) return bc;
        Skills.Skill parent = child.prereq() == null ? null : Skills.get(child.prereq());
        boolean parentOwned = parent == null || levelOf(parent) > 0;
        return parentOwned ? UiStyle.lerp(0xFF1A0E2B, bc, 0.55f) : 0xFF2A1840;
    }

    private void diamondMap(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = r - Math.abs(dy);
            fillMap(g, cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    /** Carré aux coins coupés (petits nœuds). */
    private void roundMap(GuiGraphicsExtractor g, int cx, int cy, int half, int color) {
        fillMap(g, cx - half + 1, cy - half, cx + half - 1, cy + half, color);
        fillMap(g, cx - half, cy - half + 1, cx + half, cy + half - 1, color);
    }

    private void ringMap(GuiGraphicsExtractor g, int cx, int cy, double rad, int color) {
        int steps = Math.max(32, (int) (rad * 1.2));
        for (int i = 0; i < steps; i++) {
            double a = i * (Math.PI * 2 / steps);
            int x = cx + (int) Math.round(Math.cos(a) * rad);
            int y = cy + (int) Math.round(Math.sin(a) * rad);
            fillMap(g, x, y, x + 1, y + 1, color);
        }
    }

    /** Fond non uniforme : dégradé, lueur centrale, anneaux, lueurs de branches et étoiles qui scintillent. */
    private void drawBackground(GuiGraphicsExtractor g) {
        int bands = 28;
        for (int i = 0; i < bands; i++) {
            int y0 = my0 + (my1 - my0) * i / bands, y1 = my0 + (my1 - my0) * (i + 1) / bands;
            g.fill(mx0, y0, mx1, y1, UiStyle.lerp(0xFF220F3D, 0xFF06030B, i / (bands - 1f)));
        }
        int hx = sx(0), hy = sy(0);
        for (int k = 9; k >= 1; k--) {
            diamondMap(g, hx, hy, (int) Math.round(k * 34 * zoom), withAlpha(PURPLE, 0x0E));
        }
        for (double r : new double[]{95, 165, 235}) {
            ringMap(g, hx, hy, r * zoom, 0x30B066FF);
        }
        // Lueur douce autour de chaque nœud, teintée par sa branche.
        for (Skills.Skill s : Skills.all()) {
            SkillLayout.Pos p = SkillLayout.pos(s.id());
            int r = (int) Math.round((halfOf(s) + 10) * 1.6);
            diamondMap(g, sx(p.x()), sy(p.y()), r, withAlpha(branchColor(s.branch()), 0x10));
        }
        long t = System.currentTimeMillis();
        for (int i = 0; i < 150; i++) {
            long h = (i + 1) * 0x9E3779B97F4A7C15L;
            h ^= (h >>> 29);
            double wx = ((h >>> 8) & 1023) - 512, wy = ((h >>> 24) & 1023) - 512;
            double phase = ((h >>> 40) & 255) / 40.0;
            int px = (int) Math.round(centerX() + wx * zoom * 0.75), py = (int) Math.round(centerY() + wy * zoom * 0.75);
            double br = 0.5 + 0.5 * Math.sin(t * 0.002 + phase);
            int c = withAlpha(i % 5 == 0 ? 0xFFB8F0 : 0xCDB0FF, (int) (70 + br * 160));
            int sz = i % 9 == 0 ? 2 : 1;
            fillMap(g, px, py, px + sz, py + sz, c);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        computeBounds();
        g.fill(0, 0, this.width, this.height, BLACK);
        UiStyle.panel(g, pl, pt, pl + pw, pt + ph);
        g.text(this.font, Component.literal("Arbre de compétences"), pl + 10, pt + 9, WHITE, true);
        String info = "Niv. " + ClientProgressState.level + "  XP " + ClientProgressState.xp + "/"
                + ClientProgressState.xpNeeded + "  (+1 point par niveau)";
        if (pl + 140 + info.length() * 6 > dx0 - 4) info = "Niv. " + ClientProgressState.level;
        g.text(this.font, Component.literal(info), pl + 140, pt + 9, SOFT, true);
        g.text(this.font, Component.literal("Points : " + ClientProgressState.skillPoints),
                dx0, pt + 9, GOLD, true);
        g.fill(mx0, my0, mx1, my1, MAPBG);
        drawBackground(g);

        int thick = Math.max(1, (int) Math.round(zoom * 1.5));
        int hubX = sx(0), hubY = sy(0);

        // 1) Liens (sous les nœuds)
        for (Skills.Skill s : Skills.all()) {
            SkillLayout.Pos p = SkillLayout.pos(s.id());
            int x2 = sx(p.x()), y2 = sy(p.y());
            int ex = hubX, ey = hubY;
            if (s.prereq() != null) {
                SkillLayout.Pos q = SkillLayout.pos(s.prereq());
                ex = sx(q.x());
                ey = sy(q.y());
            }
            int ec = edgeColor(s);
            line(g, ex - 1, ey - 1, x2 - 1, y2 - 1, withAlpha(ec, 0x38), thick + 2); // halo
            line(g, ex, ey, x2, y2, ec, thick);
        }

        // 2) Nœud d'origine
        int hh = Math.max(5, (int) Math.round(9 * zoom));
        diamondMap(g, hubX, hubY, hh + 3, withAlpha(GOLD, 0x90));
        diamondMap(g, hubX, hubY, hh + 1, WHITE);
        diamondMap(g, hubX, hubY, hh, PURPLE);
        diamondMap(g, hubX, hubY, Math.max(2, hh / 2), WHITE);

        // 3) Libellés de branches
        for (Skills.Branch b : Skills.Branch.values()) {
            SkillLayout.Pos lp = SkillLayout.branchLabelPos(b);
            int tx = sx(lp.x()) - b.label.length() * 3, ty = sy(lp.y()) - 4;
            if (tx >= mx0 && tx + b.label.length() * 6 <= mx1 && ty >= my0 && ty + 9 <= my1) {
                g.text(this.font, Component.literal(b.label), tx, ty, GREY, true);
            }
        }

        // 4) Nœuds
        Skills.Skill hover = inMap(mouseX, mouseY) ? hit(mouseX, mouseY) : null;
        for (Skills.Skill s : Skills.all()) drawNode(g, s, s == selected);

        // 5) Info-bulle au survol
        if (hover != null) {
            String label = hover.name() + "  " + levelOf(hover) + "/" + hover.maxLevel();
            int w = label.length() * 6 + 8;
            int tx = Math.min(mouseX + 10, mx1 - w), ty = Math.max(my0, mouseY - 16);
            fillMap(g, tx, ty, tx + w, ty + 13, 0xF0000000);
            if (tx >= mx0) g.text(this.font, Component.literal(label), tx + 4, ty + 3, WHITE, false);
        }

        // Cadre de la carte
        g.fill(mx0 - 1, my0 - 1, mx1 + 1, my0, 0xFF6A35AD);
        g.fill(mx0 - 1, my1, mx1 + 1, my1 + 1, 0xFF6A35AD);
        g.fill(mx0 - 1, my0, mx0, my1, 0xFF6A35AD);
        g.fill(mx1, my0, mx1 + 1, my1, 0xFF6A35AD);

        drawMiniMap(g);
        drawDetails(g);

        g.text(this.font, Component.literal("Glisser = déplacer | Molette = zoom | Double-clic = améliorer"),
                mx0 + 4, my0 + 3, SOFT, true);
        resetButton.setMessage(Component.literal(resetArmed ? "Confirmer ?" : "Réinitialiser"));
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void drawNode(GuiGraphicsExtractor g, Skills.Skill s, boolean isSelected) {
        SkillLayout.Pos p = SkillLayout.pos(s.id());
        int x = sx(p.x()), y = sy(p.y());
        int half = halfOf(s);
        SkillLayout.Rarity rarity = SkillLayout.rarity(s);
        State st = stateOf(s);
        int bc = branchColor(s.branch());
        boolean sharp = rarity != SkillLayout.Rarity.SMALL && rarity != SkillLayout.Rarity.MEDIUM;
        boolean top = rarity == SkillLayout.Rarity.LEGENDARY || rarity == SkillLayout.Rarity.ULTIMATE;
        int r = sharp ? half + 2 : half;

        // Halos : rare = teinte de branche ; légendaire = or ; ultime = rouge sombre puis or
        if (rarity == SkillLayout.Rarity.ULTIMATE) diamondMap(g, x, y, r + 8, withAlpha(DARK_RED, 0xC0));
        if (top) {
            diamondMap(g, x, y, r + 5, GOLD);
            diamondMap(g, x, y, r + 4, PANEL);
        } else if (rarity == SkillLayout.Rarity.RARE) {
            diamondMap(g, x, y, r + 3, withAlpha(bc, 0x80));
        }
        if (isSelected) {
            if (sharp) diamondMap(g, x, y, r + 2, WHITE); else roundMap(g, x, y, half + 2, WHITE);
        }
        // AVAILABLE : halo pulsant pour montrer ce qui est achetable
        if (st == State.AVAILABLE) {
            double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() * 0.005);
            int pa = (int) (60 + pulse * 120);
            if (sharp) diamondMap(g, x, y, r + 3, withAlpha(WHITE, pa)); else roundMap(g, x, y, half + 3, withAlpha(WHITE, pa));
        }
        int border, fill;
        switch (st) {
            case OWNED -> { border = UiStyle.lerp(bc, WHITE, 0.45f); fill = UiStyle.lerp(0xFF2A1450, bc, 0.7f); }
            case AVAILABLE -> { border = WHITE; fill = UiStyle.lerp(0xFF1B1030, bc, 0.35f); }
            case LOCKED -> { border = UiStyle.lerp(0xFF3A2C4D, bc, 0.3f); fill = 0xFF1B1228; }
            default -> { border = 0xFF4A3F5C; fill = 0xFF120C1C; }
        }
        if (sharp) {
            diamondMap(g, x, y, r, border);
            diamondMap(g, x, y, Math.max(1, r - 2), fill);
            if (st == State.OWNED) diamondMap(g, x, y, Math.max(1, r / 3), WHITE);
        } else {
            roundMap(g, x, y, half, border);
            roundMap(g, x, y, Math.max(1, half - 1), fill);
            if (st == State.OWNED) fillMap(g, x - 1, y - 1, x + 1, y + 1, WHITE);
        }

        int lvl = levelOf(s);
        if (lvl > 0 && half >= 6 && x - 3 >= mx0 && x + 6 <= mx1 && y - 4 >= my0 && y + 6 <= my1) {
            g.text(this.font, Component.literal(String.valueOf(lvl)), x - 2, y - 4, WHITE, false);
        }
    }

    private void drawMiniMap(GuiGraphicsExtractor g) {
        int x0 = mx0 + 4, y1 = my1 - 4, y0 = y1 - MINI, x1 = x0 + MINI;
        g.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, PURPLE);
        g.fill(x0, y0, x1, y1, 0xF00A0610);
        double scale = MINI / (2 * MAP_RADIUS);
        for (Skills.Skill s : Skills.all()) {
            SkillLayout.Pos p = SkillLayout.pos(s.id());
            int px = x0 + (int) Math.round((p.x() + MAP_RADIUS) * scale);
            int py = y0 + (int) Math.round((p.y() + MAP_RADIUS) * scale);
            State st = stateOf(s);
            int c = st == State.OWNED ? PURPLE_BRIGHT : st == State.AVAILABLE ? WHITE : GREY;
            fillClip(g, px - 1, py - 1, px + 1, py + 1, c, x0, y0, x1, y1);
        }
        // Rectangle de la zone visible
        double wl = (mx0 - centerX()) / zoom, wr = (mx1 - centerX()) / zoom;
        double wt = (my0 - centerY()) / zoom, wb = (my1 - centerY()) / zoom;
        int vx0 = x0 + (int) Math.round((wl + MAP_RADIUS) * scale), vx1 = x0 + (int) Math.round((wr + MAP_RADIUS) * scale);
        int vy0 = y0 + (int) Math.round((wt + MAP_RADIUS) * scale), vy1 = y0 + (int) Math.round((wb + MAP_RADIUS) * scale);
        fillClip(g, vx0, vy0, vx1, vy0 + 1, GOLD, x0, y0, x1, y1);
        fillClip(g, vx0, vy1 - 1, vx1, vy1, GOLD, x0, y0, x1, y1);
        fillClip(g, vx0, vy0, vx0 + 1, vy1, GOLD, x0, y0, x1, y1);
        fillClip(g, vx1 - 1, vy0, vx1, vy1, GOLD, x0, y0, x1, y1);
    }

    private void drawDetails(GuiGraphicsExtractor g) {
        int dy = my0, dh = (pt + ph - 58) - my0;
        UiStyle.inset(g, dx0, dy, dx0 + DW, dy + dh);
        boolean canBuy = false;
        if (selected == null) {
            lines(g, wrap("Clique sur un nœud pour voir ses détails.", 20), dx0 + 4, dy + 4, SOFT);
        } else {
            Skills.Skill s = selected;
            int lvl = levelOf(s);
            int y = dy + 4;
            y = lines(g, wrap(s.name(), 20), dx0 + 4, y, WHITE);
            y = lines(g, wrap(s.branch().label + " - " + SkillLayout.rarity(s).label, 20), dx0 + 4, y, GREY);
            y = lines(g, wrap("État : " + switch (stateOf(s)) {
                case OWNED -> "acquise";
                case AVAILABLE -> "achetable";
                case LOCKED -> "verrouillée";
                case SOON -> "bientôt";
            }, 20), dx0 + 4, y, UiStyle.PURPLE_LIGHT);
            y += 3;
            y = lines(g, wrap(s.description(), 20), dx0 + 4, y, SOFT);
            y += 3;
            y = lines(g, wrap("Niveau : " + lvl + " / " + s.maxLevel(), 20), dx0 + 4, y, WHITE);
            y = lines(g, wrap("Effet : " + s.effect(), 20), dx0 + 4, y, SOFT);
            if (lvl < s.maxLevel()) {
                y = lines(g, wrap("Coût : " + s.costOfNext(lvl) + " pt", 20), dx0 + 4, y, GOLD);
            }
            String reason = reasonFor(s);
            if (reason != null) {
                y += 3;
                lines(g, wrap(reason, 20), dx0 + 4, y, REASON);
            }
            canBuy = reason == null;
        }
        buyButton.active = canBuy;
    }

    private int lines(GuiGraphicsExtractor g, List<String> ls, int x, int y, int color) {
        for (String l : ls) {
            g.text(this.font, Component.literal(l), x, y, color, true);
            y += 11;
        }
        return y;
    }

    /** Retour à la ligne simple par nombre de caractères (évite toute dépendance à l'API de mesure). */
    private static List<String> wrap(String text, int maxChars) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > maxChars) {
                out.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) out.add(line.toString());
        return out;
    }

    // ------------------------------------------------------------------ souris

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true; // boutons
        if ((event.button() == 0 || event.button() == 1) && inMap(event.x(), event.y())) {
            Skills.Skill h = hit(event.x(), event.y());
            if (h != null) {
                selected = h;
                resetArmed = false;
                // Double-clic ou clic droit sur un nœud achetable : amélioration directe.
                if ((doubleClick || event.button() == 1) && stateOf(h) != State.SOON && reasonFor(h) == null) {
                    ClientPlayNetworking.send(new ModPackets.BuySkillC2S(h.id()));
                }
            }
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging) {
            double limit = 420 * zoom;
            panX = Math.max(-limit, Math.min(limit, panX + dragX));
            panY = Math.max(-limit, Math.min(limit, panY + dragY));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (inMap(x, y) && scrollY != 0) {
            zoom = Math.max(0.35, Math.min(2.5, zoom * (scrollY > 0 ? 1.15 : 1 / 1.15)));
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
