package com.dragonqueen.flight;

import com.dragonqueen.DragonQueenMod;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.progression.Progression;
import com.dragonqueen.skills.Skills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Vol personnel des Dragons de naissance (stade 3 minimum). On utilise le vol de Minecraft
 * (double-saut pour décoller, espace/Maj pour monter/descendre), accordé et retiré par le SERVEUR :
 * un humain, un infecté ou un Dragon de stade 1-2 ne peut jamais voler. Le vol consomme de l'énergie
 * (réduite par « Endurance de vol ») ; sans énergie, on retombe. « Accélération » augmente la vitesse.
 * Appelé toutes les 10 ticks par joueur.
 */
public final class Flight {
    private Flight() {}

    public static final int MIN_STAGE = 3;
    private static final float COST_PER_CALL = 4.0f; // par appel (0,5 s) => 8 d'énergie par seconde
    private static final Set<UUID> granted = new HashSet<>();

    public static void tick(ServerPlayer p, PlayerData d) {
        boolean creativeLike = p.isCreative() || p.isSpectator();
        Abilities ab = p.getAbilities();
        UUID id = p.getUUID();
        boolean eligible = d.isDragon() && d.stage >= MIN_STAGE && !creativeLike;
        if (!eligible) {
            if (granted.remove(id) && !creativeLike) {
                ab.mayfly = false;
                ab.flying = false;
                p.onUpdateAbilities();
            }
            return;
        }
        boolean changed = false;
        if (d.energy > COST_PER_CALL) {
            if (!ab.mayfly) {
                ab.mayfly = true;
                granted.add(id);
                changed = true;
            }
            float speed = 0.05f * (1.0f + 0.10f * Skills.level(d, "accel"));
            if (Math.abs(ab.getFlyingSpeed() - speed) > 1e-4f) {
                ab.setFlyingSpeed(speed);
                changed = true;
            }
        } else if (ab.mayfly) {
            ab.mayfly = false;
            ab.flying = false;
            changed = true;
        }
        if (ab.flying) {
            float cost = COST_PER_CALL * (1.0f - 0.10f * Skills.level(d, "stamina"));
            if (!Progression.tryConsumeEnergy(d, cost)) {
                ab.flying = false;
                ab.mayfly = false;
                changed = true;
            }
            DragonQueenMod.syncProgress(p);
        }
        if (changed) p.onUpdateAbilities();
    }

    public static void onDisconnect(UUID id) {
        granted.remove(id);
    }
}
