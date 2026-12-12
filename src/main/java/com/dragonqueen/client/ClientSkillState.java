package com.dragonqueen.client;

import java.util.HashMap;
import java.util.Map;

/** Copie client des niveaux de compétences, affichage uniquement. Le serveur est la source de vérité. */
public final class ClientSkillState {
    public static Map<String, Integer> levels = new HashMap<>();

    private ClientSkillState() {}

    public static void reset() {
        levels = new HashMap<>();
    }
}
