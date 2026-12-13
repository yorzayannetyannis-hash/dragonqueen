package com.dragonqueen.command;

import com.dragonqueen.DragonQueenMod;
import com.dragonqueen.data.Origin;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.data.PlayerDataStore;
import com.dragonqueen.progression.Progression;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Commandes /dragonqueen : race, evolve, xp, level, skillpoints, info, help.
 * Pas encore implémentées (systèmes absents) : infection, power, blade, dragon, reload.
 */
public final class DragonQueenCommand {
    private DragonQueenCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("dragonqueen")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));

        root.then(Commands.literal("race")
                .then(Commands.literal("get")
                        .then(Commands.argument("joueur", EntityArgument.player()).executes(DragonQueenCommand::raceGet)))
                .then(Commands.literal("set")
                        .then(Commands.argument("joueur", EntityArgument.player())
                                .then(Commands.literal("human").executes(c -> raceSet(c, Origin.HUMAN)))
                                .then(Commands.literal("dragon").executes(c -> raceSet(c, Origin.DRAGON)))))
                .then(Commands.literal("reset")
                        .then(Commands.argument("joueur", EntityArgument.player())
                                .executes(DragonQueenCommand::resetAsk)
                                .then(Commands.literal("confirm").executes(DragonQueenCommand::resetDo)))));

        // evolve <joueur> 1..5 : un littéral par stade, donc autocomplétion native.
        LiteralArgumentBuilder<CommandSourceStack> evolve = Commands.literal("evolve");
        var target = Commands.argument("joueur", EntityArgument.player());
        for (int s = 1; s <= Progression.MAX_STAGE; s++) {
            final int stage = s;
            target.then(Commands.literal(String.valueOf(s)).executes(c -> evolveTo(c, stage)));
        }
        root.then(evolve.then(target));

        root.then(Commands.literal("xp")
                .then(Commands.literal("add").then(Commands.argument("joueur", EntityArgument.player())
                        .then(Commands.argument("quantite", IntegerArgumentType.integer(1, 1_000_000))
                                .executes(c -> xp(c, false)))))
                .then(Commands.literal("set").then(Commands.argument("joueur", EntityArgument.player())
                        .then(Commands.argument("quantite", IntegerArgumentType.integer(0, 1_000_000))
                                .executes(c -> xp(c, true))))));

        root.then(Commands.literal("level").then(Commands.literal("set")
                .then(Commands.argument("joueur", EntityArgument.player())
                        .then(Commands.argument("niveau", IntegerArgumentType.integer(1, Progression.MAX_LEVEL))
                                .executes(DragonQueenCommand::levelSet)))));

        root.then(Commands.literal("skillpoints").then(Commands.literal("add")
                .then(Commands.argument("joueur", EntityArgument.player())
                        .then(Commands.argument("quantite", IntegerArgumentType.integer(1, 10_000))
                                .executes(DragonQueenCommand::skillAdd)))));

        root.then(Commands.literal("infection")
                .then(Commands.literal("give").then(Commands.argument("joueur", EntityArgument.player())
                        .executes(DragonQueenCommand::infGive)))
                .then(Commands.literal("remove").then(Commands.argument("joueur", EntityArgument.player())
                        .executes(DragonQueenCommand::infRemove)))
                .then(Commands.literal("get").then(Commands.argument("joueur", EntityArgument.player())
                        .executes(DragonQueenCommand::infGet)))
                .then(Commands.literal("stage").then(Commands.argument("joueur", EntityArgument.player())
                        .then(Commands.argument("niveau", IntegerArgumentType.integer(1, Progression.MAX_INFECTION))
                                .executes(DragonQueenCommand::infStage)))));

        root.then(Commands.literal("dragon")
                .then(Commands.literal("summon").then(Commands.argument("joueur", EntityArgument.player()).executes(c -> {
                    ServerPlayer t = EntityArgument.getPlayer(c, "joueur");
                    PlayerData dd = DragonQueenMod.store().get(t.getUUID());
                    if (!dd.isDragon()) return fail(c, t, "n'est pas un Dragon de naissance");
                    com.dragonqueen.dragon.DragonMount.recall(t);
                    com.dragonqueen.dragon.DragonMount.toggle(t, dd, true);
                    DragonQueenMod.store().logAdmin(c.getSource().getTextName() + " -> dragon summon sur " + t.getName().getString());
                    ok(c, "Dragon invoqué pour " + t.getName().getString(), true);
                    return 1;
                })))
                .then(Commands.literal("remove").then(Commands.argument("joueur", EntityArgument.player()).executes(c -> {
                    ServerPlayer t = EntityArgument.getPlayer(c, "joueur");
                    com.dragonqueen.dragon.DragonMount.recall(t);
                    DragonQueenMod.store().logAdmin(c.getSource().getTextName() + " -> dragon remove sur " + t.getName().getString());
                    ok(c, "Dragon retiré pour " + t.getName().getString(), true);
                    return 1;
                }))));

        root.then(Commands.literal("blade").then(Commands.literal("give")
                .then(Commands.argument("joueur", EntityArgument.player()).executes(c -> {
                    ServerPlayer t = EntityArgument.getPlayer(c, "joueur");
                    PlayerData bd = DragonQueenMod.store().get(t.getUUID());
                    if (!com.dragonqueen.abilities.Abilities.grantBlade(t, bd, true)) {
                        return fail(c, t, "n'est pas un Dragon de naissance (la Queen's Blade lui est interdite)");
                    }
                    commit(c, t, "blade give");
                    ok(c, "Queen's Blade remise à " + t.getName().getString(), true);
                    return 1;
                }))));

        root.then(Commands.literal("info")
                .then(Commands.argument("joueur", EntityArgument.player()).executes(DragonQueenCommand::info)));
        root.then(Commands.literal("help").executes(DragonQueenCommand::help));

        d.register(root);

        // Commande ouverte à tous : réponse à une proposition d'infection.
        d.register(Commands.literal("sangdragon")
                .then(Commands.literal("accept").executes(c -> {
                    com.dragonqueen.infection.Infection.answer(c.getSource().getPlayerOrException(), true);
                    return 1;
                }))
                .then(Commands.literal("refuse").executes(c -> {
                    com.dragonqueen.infection.Infection.answer(c.getSource().getPlayerOrException(), false);
                    return 1;
                })));
    }

    // --- race ---------------------------------------------------------------

    private static int raceGet(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        Origin o = DragonQueenMod.store().get(t.getUUID()).origin();
        ok(ctx, t.getName().getString() + " : origine = " + o.key(), false);
        return 1;
    }

    private static int raceSet(CommandContext<CommandSourceStack> ctx, Origin origin) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        setOrigin(ctx, t, origin, "race set " + origin.key());
        ok(ctx, t.getName().getString() + " est maintenant : " + origin.key(), true);
        return 1;
    }

    private static int resetAsk(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        ctx.getSource().sendFailure(Component.literal("Réinitialiser l'origine de " + t.getName().getString()
                + " ? Efface sa progression. Refais la commande en ajoutant : confirm"));
        return 0;
    }

    private static int resetDo(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        setOrigin(ctx, t, Origin.NONE, "race reset");
        ok(ctx, "Origine de " + t.getName().getString() + " réinitialisée (menu de choix à sa prochaine connexion).", true);
        return 1;
    }

    private static void setOrigin(CommandContext<CommandSourceStack> ctx, ServerPlayer t, Origin o, String action) {
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        d.setOrigin(o);
        Progression.onOriginChanged(d);
        commit(ctx, t, action);
    }

    // --- progression --------------------------------------------------------

    private static int evolveTo(CommandContext<CommandSourceStack> ctx, int stage) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        if (!Progression.forceStage(d, stage)) return fail(ctx, t, "n'est pas un Dragon de naissance");
        commit(ctx, t, "evolve " + stage);
        com.dragonqueen.abilities.Abilities.playEvolveEffect(t);
        if (com.dragonqueen.abilities.Abilities.grantBlade(t, d, false)) commit(ctx, t, "blade auto");
        ok(ctx, t.getName().getString() + " -> " + Progression.stageName(stage), true);
        return 1;
    }

    private static int xp(CommandContext<CommandSourceStack> ctx, boolean set) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        int q = IntegerArgumentType.getInteger(ctx, "quantite");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        if (!d.isDragon()) return fail(ctx, t, "n'est pas un Dragon de naissance");
        if (set) Progression.setXp(d, q); else Progression.addXp(d, q);
        commit(ctx, t, "xp " + (set ? "set " : "add ") + q);
        ok(ctx, t.getName().getString() + " : niveau " + d.level + ", xp " + d.xp, true);
        return 1;
    }

    private static int levelSet(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        int lv = IntegerArgumentType.getInteger(ctx, "niveau");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        if (!Progression.setLevel(d, lv)) return fail(ctx, t, "n'est pas un Dragon de naissance");
        commit(ctx, t, "level set " + lv);
        ok(ctx, t.getName().getString() + " : niveau " + d.level, true);
        return 1;
    }

    private static int skillAdd(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        int q = IntegerArgumentType.getInteger(ctx, "quantite");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        if (!Progression.addSkillPoints(d, q)) return fail(ctx, t, "n'est pas un Dragon de naissance");
        commit(ctx, t, "skillpoints add " + q);
        ok(ctx, t.getName().getString() + " : " + d.skillPoints + " points de compétence", true);
        return 1;
    }

    // --- infection ------------------------------------------------------------

    private static int infGive(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        if (!Progression.infect(d)) return fail(ctx, t, "n'est pas un humain sain (Dragon, sans origine ou déjà infecté)");
        commit(ctx, t, "infection give");
        ok(ctx, t.getName().getString() + " est infecté (stade 1)", true);
        return 1;
    }

    private static int infRemove(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        if (!Progression.removeInfection(d)) return fail(ctx, t, "n'est pas infecté");
        commit(ctx, t, "infection remove");
        ok(ctx, "Infection retirée à " + t.getName().getString(), true);
        return 1;
    }

    private static int infGet(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        ok(ctx, t.getName().getString() + " : infection = " + (d.infection == 0 ? "aucune" : "stade " + d.infection
                + " (xp " + d.infectionXp + ")"), false);
        return 1;
    }

    private static int infStage(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        int st = IntegerArgumentType.getInteger(ctx, "niveau");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        if (!Progression.setInfectionStage(d, st)) return fail(ctx, t, "n'est pas un humain");
        commit(ctx, t, "infection stage " + st);
        ok(ctx, t.getName().getString() + " : infection stade " + st, true);
        return 1;
    }

    private static int info(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer t = EntityArgument.getPlayer(ctx, "joueur");
        PlayerData d = DragonQueenMod.store().get(t.getUUID());
        ok(ctx, t.getName().getString() + " | origine=" + d.origin().key()
                + " | stade=" + d.stage + " (" + Progression.stageName(d.stage) + ")"
                + " | niveau=" + d.level + " | xp=" + d.xp + "/" + Progression.xpForNext(d.level)
                + " | points=" + d.skillPoints + " | infection=" + d.infection
                + " | énergie=" + Math.round(d.energy) + "/" + Math.round(Progression.maxEnergy(d)), false);
        return 1;
    }

    private static int help(CommandContext<CommandSourceStack> ctx) {
        ok(ctx, "/dragonqueen race get|set|reset | evolve <joueur> 1-5 | xp add|set | level set | skillpoints add | infection give|remove|get|stage | blade give | dragon summon|remove | info | help", false);
        return 1;
    }

    // --- utilitaires --------------------------------------------------------

    /** Sauvegarde, synchronise et journalise une modification admin. */
    private static void commit(CommandContext<CommandSourceStack> ctx, ServerPlayer t, String action) {
        PlayerDataStore store = DragonQueenMod.store();
        store.markDirty(t.getUUID());
        store.saveNow(t.getUUID());
        DragonQueenMod.pushState(t);
        store.logAdmin(ctx.getSource().getTextName() + " -> " + action + " sur " + t.getName().getString());
    }

    private static void ok(CommandContext<CommandSourceStack> ctx, String msg, boolean broadcast) {
        ctx.getSource().sendSuccess(() -> Component.literal(msg), broadcast);
    }

    private static int fail(CommandContext<CommandSourceStack> ctx, ServerPlayer t, String why) {
        ctx.getSource().sendFailure(Component.literal(t.getName().getString() + " " + why));
        return 0;
    }
}
