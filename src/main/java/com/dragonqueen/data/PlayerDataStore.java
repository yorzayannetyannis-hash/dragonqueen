package com.dragonqueen.data;

import com.dragonqueen.DragonQueenMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stockage serveur : un fichier JSON par joueur dans <monde>/dragonqueen/players/.
 * - Écriture différée : on marque "dirty", on écrit périodiquement / à la déconnexion.
 * - Écriture atomique (fichier temporaire puis déplacement) + copie de secours .bak.
 * - Chargement validé : fichier corrompu -> mis de côté (.corrupt), essai du .bak.
 * Toutes les méthodes sont appelées depuis le thread serveur.
 */
public class PlayerDataStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path dir;
    private final Path adminLog;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();
    private final Set<UUID> dirty = new HashSet<>();

    public PlayerDataStore(Path worldRoot) {
        Path base = worldRoot.resolve("dragonqueen");
        this.dir = base.resolve("players");
        this.adminLog = base.resolve("admin-actions.log");
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            DragonQueenMod.LOGGER.error("Impossible de créer le dossier de données {}", dir, e);
        }
    }

    /** Retourne les données du joueur, en les chargeant si besoin. Jamais null. */
    public PlayerData get(UUID id) {
        return cache.computeIfAbsent(id, this::load);
    }

    public void markDirty(UUID id) {
        dirty.add(id);
    }

    /** Sauvegarde immédiate d'un joueur (changement important, déconnexion). */
    public void saveNow(UUID id) {
        PlayerData data = cache.get(id);
        if (data == null) return;
        if (write(id, data)) dirty.remove(id);
    }

    /** Sauvegarde groupée de tous les joueurs modifiés (appel périodique). */
    public void flushDirty() {
        if (dirty.isEmpty()) return;
        for (UUID id : new HashSet<>(dirty)) saveNow(id);
    }

    /** Sauvegarde puis décharge (déconnexion). */
    public void saveAndUnload(UUID id) {
        saveNow(id);
        cache.remove(id);
        dirty.remove(id);
    }

    public void saveAll() {
        for (UUID id : cache.keySet()) saveNow(id);
    }

    /** Journal des actions administrateur (ajout en fin de fichier). */
    public void logAdmin(String line) {
        DragonQueenMod.LOGGER.info("[admin] {}", line);
        try {
            Files.writeString(adminLog, Instant.now() + " " + line + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            DragonQueenMod.LOGGER.error("Écriture du journal admin impossible", e);
        }
    }

    // ------------------------------------------------------------------

    private Path file(UUID id) {
        return dir.resolve(id + ".json");
    }

    private PlayerData load(UUID id) {
        Path f = file(id);
        Path bak = dir.resolve(id + ".json.bak");
        PlayerData data = tryRead(f);
        if (data == null && Files.exists(f)) {
            quarantine(f);
            data = tryRead(bak);
            if (data != null) {
                DragonQueenMod.LOGGER.warn("Données de {} restaurées depuis la sauvegarde de secours", id);
                dirty.add(id);
            }
        }
        if (data == null) data = new PlayerData();
        return validate(data);
    }

    private PlayerData tryRead(Path f) {
        if (!Files.exists(f)) return null;
        try {
            String json = Files.readString(f, StandardCharsets.UTF_8);
            PlayerData d = GSON.fromJson(json, PlayerData.class);
            return d; // null si fichier vide
        } catch (Exception e) {
            DragonQueenMod.LOGGER.error("Lecture impossible de {}", f, e);
            return null;
        }
    }

    private void quarantine(Path f) {
        try {
            Path target = f.resolveSibling(f.getFileName() + ".corrupt-" + System.currentTimeMillis());
            Files.move(f, target, StandardCopyOption.REPLACE_EXISTING);
            DragonQueenMod.LOGGER.error("Fichier corrompu mis de côté : {}", target);
        } catch (IOException e) {
            DragonQueenMod.LOGGER.error("Impossible de mettre {} de côté", f, e);
        }
    }

    /** Valide / migre. Toute valeur hors plage est ramenée à une valeur sûre. */
    private PlayerData validate(PlayerData d) {
        if (d.schemaVersion > PlayerData.SCHEMA_VERSION) {
            DragonQueenMod.LOGGER.warn("Données écrites par une version plus récente du mod (schéma {})", d.schemaVersion);
        }
        if (Origin.fromId(d.origin) == Origin.NONE) d.origin = Origin.NONE.id();
        // v1 -> v2 : un Dragon sans progression reçoit les valeurs de départ.
        if (d.schemaVersion < 2 && d.isDragon() && d.stage == 0) {
            com.dragonqueen.progression.Progression.onOriginChanged(d);
        }
        // v3 -> v4 : un Dragon qui n'a encore rien dépensé ni reçu de points reçoit les points de départ
        // (ceux qui avaient choisi avant leur introduction ne pouvaient rien acheter).
        if (d.schemaVersion < 4 && d.isDragon() && d.skillPoints == 0 && d.skills.isEmpty()) {
            d.skillPoints = com.dragonqueen.progression.Progression.STARTER_SKILL_POINTS;
        }
        com.dragonqueen.progression.Progression.sanitize(d);
        // v5 -> v6 : Dragons dont le stade/niveau avait été forcé sans points -> on complète une fois.
        if (d.schemaVersion < 6 && d.isDragon()) {
            com.dragonqueen.progression.Progression.grantMissingPoints(d);
        }
        d.schemaVersion = PlayerData.SCHEMA_VERSION;
        return d;
    }

    private boolean write(UUID id, PlayerData data) {
        Path f = file(id);
        Path tmp = dir.resolve(id + ".json.tmp");
        Path bak = dir.resolve(id + ".json.bak");
        try {
            Files.writeString(tmp, GSON.toJson(data), StandardCharsets.UTF_8);
            if (Files.exists(f)) Files.copy(f, bak, StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            DragonQueenMod.LOGGER.error("Sauvegarde impossible pour {}", id, e);
            return false;
        }
    }
}
