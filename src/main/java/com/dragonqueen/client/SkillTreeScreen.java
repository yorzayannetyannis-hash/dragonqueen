package com.dragonqueen.client;

import com.dragonqueen.network.ModPackets;
import com.dragonqueen.skills.Skills;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Arbre de compétences (touche H) : 6 onglets de branches à gauche, la liste des compétences
 * au centre, le détail à droite. Chaque information sur sa propre ligne, texte blanc sur fond sombre.
 * Le client n'envoie que des DEMANDES (acheter / réinitialiser) ; le serveur décide.
 */
public class SkillTreeScreen extends Screen {
    private static final int BLACK = 0xFF0A0610;
    private static final int PANEL = 0xFF140A22;
    private static final int COLUMN = 0xFF211238;
    private static final int PURPLE = 0xFF8A2BE2;
    private static final int DARK_RED = 0xFF5A0F1E;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SOFT = 0xFFE9D8FF;
    private static final int GOLD = 0xFFD4AF37;
    private static final int GREY = 0xFF8A7F99;
    private static final int REASON = 0xFFFF9A9A;

    private static final int PW = 440;
    private static final int PH = 250;

    private Skills.Branch branch = Skills.Branch.PUISSANCE;
    private Skills.Skill selected;
    private final List<Button> tabs = new ArrayList<>();
    private final Map<Skills.Skill, Button> skillButtons = new LinkedHashMap<>();
    private Button buyButton;
    private Button resetButton;
    private boolean resetArmed = false;

    public SkillTreeScreen() {
        super(Component.literal("Arbre de compétences"));
    }

    private int left() {
        return (this.width - PW) / 2;
    }

    private int top() {
        return (this.height - PH) / 2;
    }

    @Override
    protected void init() {
        int left = left(), top = top();
        tabs.clear();
        skillButtons.clear();

        Skills.Branch[] branches = Skills.Branch.values();
        for (int i = 0; i < branches.length; i++) {
            final Skills.Branch b = branches[i];
            Button tab = Button.builder(Component.literal(b.label), btn -> selectBranch(b))
                    .bounds(left + 8, top + 30 + i * 22, 118, 20).build();
            tabs.add(addRenderableWidget(tab));
        }

        for (Skills.Branch b : branches) {
            List<Skills.Skill> list = Skills.inBranch(b);
            for (int i = 0; i < list.size(); i++) {
                final Skills.Skill s = list.get(i);
                Button btn = Button.builder(Component.literal(s.name()), x -> selected = s)
                        .bounds(left + 134, top + 30 + i * 22, 160, 20).build();
                skillButtons.put(s, addRenderableWidget(btn));
            }
        }

        buyButton = addRenderableWidget(Button.builder(Component.literal("Améliorer"), b -> {
            if (selected != null) ClientPlayNetworking.send(new ModPackets.BuySkillC2S(selected.id()));
        }).bounds(left + 304, top + PH - 52, 128, 20).build());

        resetButton = addRenderableWidget(Button.builder(Component.literal("Réinitialiser"), b -> {
            if (!resetArmed) {
                resetArmed = true; // 1er clic : demande confirmation
            } else {
                ClientPlayNetworking.send(new ModPackets.ResetSkillsC2S());
                resetArmed = false;
            }
        }).bounds(left + 8, top + PH - 28, 118, 20).build());

        selectBranch(branch);
    }

    private void selectBranch(Skills.Branch b) {
        this.branch = b;
        this.resetArmed = false;
        List<Skills.Skill> list = Skills.inBranch(b);
        if (selected == null || selected.branch() != b) selected = list.isEmpty() ? null : list.get(0);
        for (Map.Entry<Skills.Skill, Button> e : skillButtons.entrySet()) {
            e.getValue().visible = e.getKey().branch() == b;
        }
    }

    private static int levelOf(Skills.Skill s) {
        return ClientSkillState.levels.getOrDefault(s.id(), 0);
    }

    private String reasonFor(Skills.Skill s) {
        return Skills.blockReason(ClientProgressState.stage, ClientProgressState.level,
                ClientProgressState.skillPoints, ClientSkillState.levels, s);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int left = left(), top = top();
        g.fill(0, 0, this.width, this.height, BLACK);
        g.fill(left, top, left + PW, top + PH, PANEL);
        g.fill(left, top, left + PW, top + 2, PURPLE);
        g.fill(left, top + PH - 2, left + PW, top + PH, DARK_RED);

        g.text(this.font, Component.literal("Arbre de compétences"), left + 8, top + 10, WHITE, true);
        g.text(this.font, Component.literal("Points : " + ClientProgressState.skillPoints),
                left + PW - 90, top + 10, GOLD, true);

        // Libellés des boutons (niveau actuel / max) et pastille d'état
        for (Map.Entry<Skills.Skill, Button> e : skillButtons.entrySet()) {
            Skills.Skill s = e.getKey();
            Button b = e.getValue();
            b.setMessage(Component.literal(s.name() + " " + levelOf(s) + "/" + s.maxLevel()));
            if (b.visible) {
                int color = levelOf(s) > 0 ? PURPLE : (reasonFor(s) == null ? GOLD : GREY);
                g.fill(left + 297, b.getY() + 7, left + 303, b.getY() + 13, color);
                if (s == selected) {
                    g.fill(left + 132, b.getY(), left + 134, b.getY() + 20, GOLD);
                }
            }
        }
        for (int i = 0; i < tabs.size(); i++) {
            if (Skills.Branch.values()[i] == branch) {
                g.fill(left + 6, tabs.get(i).getY(), left + 8, tabs.get(i).getY() + 20, PURPLE);
            }
        }

        // Panneau de détails
        int dx = left + 304, dy = top + 30, dw = 128, dh = PH - 30 - 58;
        g.fill(dx, dy, dx + dw, dy + dh, COLUMN);
        boolean canBuy = false;
        if (selected != null) {
            Skills.Skill s = selected;
            int lvl = levelOf(s);
            int y = dy + 4;
            y = lines(g, wrap(s.name(), 20), dx + 4, y, WHITE);
            y += 3;
            y = lines(g, wrap(s.description(), 20), dx + 4, y, SOFT);
            y += 3;
            y = lines(g, wrap("Niveau : " + lvl + " / " + s.maxLevel(), 20), dx + 4, y, WHITE);
            y = lines(g, wrap("Effet : " + s.effect(), 20), dx + 4, y, SOFT);
            if (lvl < s.maxLevel()) {
                y = lines(g, wrap("Coût : " + s.costOfNext(lvl) + " pt", 20), dx + 4, y, GOLD);
            }
            String reason = reasonFor(s);
            if (reason != null) {
                y += 3;
                lines(g, wrap(reason, 20), dx + 4, y, REASON);
            }
            canBuy = reason == null;
        }
        buyButton.active = canBuy;
        resetButton.setMessage(Component.literal(resetArmed ? "Confirmer ?" : "Réinitialiser"));

        // Légende
        g.text(this.font, Component.literal("Violet : acquise   Or : achetable   Gris : verrouillée"),
                left + 134, top + PH - 22, SOFT, true);
        super.extractRenderState(g, mouseX, mouseY, delta);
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

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
