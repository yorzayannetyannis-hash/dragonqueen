package com.dragonqueen.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Paquets du mod. ATTENTION (non compilé) : les noms Identifier / StreamCodec
 * suivent les noms officiels Mojang de 26.x ; à ajuster si le compilateur râle.
 */
public final class ModPackets {
    private ModPackets() {}

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> makeType(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("dragonqueen", path));
    }

    /** Serveur -> client : ouvrir l'écran de choix d'origine. */
    public record OpenSelectionS2C() implements CustomPacketPayload {
        public static final Type<OpenSelectionS2C> TYPE = makeType("open_selection");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenSelectionS2C> CODEC =
                StreamCodec.unit(new OpenSelectionS2C());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Serveur -> client : origine actuelle du joueur (source de vérité = serveur). */
    public record SyncOriginS2C(int originId) implements CustomPacketPayload {
        public static final Type<SyncOriginS2C> TYPE = makeType("sync_origin");
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncOriginS2C> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, SyncOriginS2C::originId, SyncOriginS2C::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Serveur -> client : progression (affichage HUD uniquement, le client ne peut rien modifier). */
    public record SyncProgressS2C(int stage, int level, int xp, int xpNeeded, int skillPoints,
                                  float energy, float maxEnergy) implements CustomPacketPayload {
        public static final Type<SyncProgressS2C> TYPE = makeType("sync_progress");
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncProgressS2C> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.stage);
                    buf.writeVarInt(p.level);
                    buf.writeVarInt(p.xp);
                    buf.writeVarInt(p.xpNeeded);
                    buf.writeVarInt(p.skillPoints);
                    buf.writeFloat(p.energy);
                    buf.writeFloat(p.maxEnergy);
                },
                buf -> new SyncProgressS2C(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readFloat()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Serveur -> client : niveaux de compétences (affichage ; le serveur reste la source de vérité). */
    public record SyncSkillsS2C(Map<String, Integer> levels) implements CustomPacketPayload {
        public static final Type<SyncSkillsS2C> TYPE = makeType("sync_skills");
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncSkillsS2C> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.levels.size());
                    p.levels.forEach((id, lv) -> {
                        buf.writeUtf(id);
                        buf.writeVarInt(lv);
                    });
                },
                buf -> {
                    int n = Math.min(buf.readVarInt(), 256);
                    Map<String, Integer> m = new HashMap<>();
                    for (int i = 0; i < n; i++) m.put(buf.readUtf(64), buf.readVarInt());
                    return new SyncSkillsS2C(m);
                });

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Serveur -> tous les clients : stade de chaque Dragon en ligne (pour dessiner leur apparence). */
    public record SyncStagesS2C(Map<java.util.UUID, Integer> stages) implements CustomPacketPayload {
        public static final Type<SyncStagesS2C> TYPE = makeType("sync_stages");
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncStagesS2C> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.stages.size());
                    p.stages.forEach((id, st) -> {
                        buf.writeUUID(id);
                        buf.writeVarInt(st);
                    });
                },
                buf -> {
                    int n = Math.min(buf.readVarInt(), 1024);
                    Map<java.util.UUID, Integer> m = new HashMap<>();
                    for (int i = 0; i < n; i++) m.put(buf.readUUID(), buf.readVarInt());
                    return new SyncStagesS2C(m);
                });

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Serveur -> joueur : temps de recharge d'un pouvoir qui vient d'être utilisé (affichage HUD). */
    public record CooldownS2C(int powerId, int ms) implements CustomPacketPayload {
        public static final Type<CooldownS2C> TYPE = makeType("cooldown");
        public static final StreamCodec<RegistryFriendlyByteBuf, CooldownS2C> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, CooldownS2C::powerId, ByteBufCodecs.VAR_INT, CooldownS2C::ms, CooldownS2C::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Serveur -> joueurs proches : un joueur lance un pouvoir (animation de lancement). */
    public record CastS2C(java.util.UUID player, int powerId) implements CustomPacketPayload {
        public static final Type<CastS2C> TYPE = makeType("cast");
        public static final StreamCodec<RegistryFriendlyByteBuf, CastS2C> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeUUID(p.player);
                    buf.writeVarInt(p.powerId);
                },
                buf -> new CastS2C(buf.readUUID(), buf.readVarInt()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client -> serveur : touches du cavalier (bits : 1 avant, 2 arrière, 4 gauche, 8 droite, 16 monter, 32 accélérer). */
    public record MountInputC2S(int bits) implements CustomPacketPayload {
        public static final Type<MountInputC2S> TYPE = makeType("mount_input");
        public static final StreamCodec<RegistryFriendlyByteBuf, MountInputC2S> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, MountInputC2S::bits, MountInputC2S::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Serveur -> propriétaire : état du dragon personnel (maxHp = 0 : pas de dragon). */
    public record DragonStatusS2C(float hp, float maxHp, float stamina, float maxStamina, boolean mounted)
            implements CustomPacketPayload {
        public static final Type<DragonStatusS2C> TYPE = makeType("dragon_status");
        public static final StreamCodec<RegistryFriendlyByteBuf, DragonStatusS2C> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeFloat(p.hp);
                    buf.writeFloat(p.maxHp);
                    buf.writeFloat(p.stamina);
                    buf.writeFloat(p.maxStamina);
                    buf.writeBoolean(p.mounted);
                },
                buf -> new DragonStatusS2C(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readBoolean()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client -> serveur : utiliser un pouvoir (1 = Téléportation). Le serveur valide tout. */
    public record UsePowerC2S(int powerId) implements CustomPacketPayload {
        public static final Type<UsePowerC2S> TYPE = makeType("use_power");
        public static final StreamCodec<RegistryFriendlyByteBuf, UsePowerC2S> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, UsePowerC2S::powerId, UsePowerC2S::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client -> serveur : demande d'achat d'un niveau de compétence. Le serveur valide tout. */
    public record BuySkillC2S(String id) implements CustomPacketPayload {
        public static final Type<BuySkillC2S> TYPE = makeType("buy_skill");
        public static final StreamCodec<RegistryFriendlyByteBuf, BuySkillC2S> CODEC =
                StreamCodec.composite(ByteBufCodecs.STRING_UTF8, BuySkillC2S::id, BuySkillC2S::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client -> serveur : demande de réinitialisation de l'arbre (confirmée côté écran). */
    public record ResetSkillsC2S() implements CustomPacketPayload {
        public static final Type<ResetSkillsC2S> TYPE = makeType("reset_skills");
        public static final StreamCodec<RegistryFriendlyByteBuf, ResetSkillsC2S> CODEC =
                StreamCodec.unit(new ResetSkillsC2S());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client -> serveur : demande de choix d'origine. Le serveur valide tout. */
    public record ChooseOriginC2S(int originId) implements CustomPacketPayload {
        public static final Type<ChooseOriginC2S> TYPE = makeType("choose_origin");
        public static final StreamCodec<RegistryFriendlyByteBuf, ChooseOriginC2S> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, ChooseOriginC2S::originId, ChooseOriginC2S::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
