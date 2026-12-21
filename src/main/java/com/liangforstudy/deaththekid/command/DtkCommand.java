package com.liangforstudy.deaththekid.command;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.data.KidBalance;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.StyleRank;
import com.liangforstudy.deaththekid.network.KidSync;
import com.liangforstudy.deaththekid.skill.CastResult;
import com.liangforstudy.deaththekid.skill.Skill;
import com.liangforstudy.deaththekid.skill.SkillCaster;
import com.liangforstudy.deaththekid.weapon.ShinigamiPact;
import com.liangforstudy.deaththekid.weapon.Shooter;
import com.liangforstudy.deaththekid.weapon.Trigger;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * /dtk debug command for testing (operators only). Edits the running player's KidData.
 *
 * <pre>
 * /dtk show
 * /dtk mana &lt;0-1000&gt;          /dtk maxmana &lt;100-1000&gt;
 * /dtk rank &lt;D|C|B|A|S&gt;      /dtk combo &lt;n&gt;
 * /dtk lines &lt;0-3&gt;           /dtk symmetry &lt;-100..100&gt;
 * /dtk pistol &lt;liz|patty|both&gt; &lt;0-100&gt;
 * /dtk meister &lt;true|false&gt;  /dtk contracted &lt;true|false&gt;
 * /dtk cast &lt;1-5&gt;           /dtk cooldown &lt;skill&gt; &lt;ticks&gt;   /dtk cooldowns reset
 * /dtk pact give            /dtk fire &lt;left|right|both&gt;
 * /dtk config                 (server config values that differ from the default)
 * /dtk reset
 * </pre>
 */
public final class DtkCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> rank = Commands.literal("rank");
        for (StyleRank r : StyleRank.values()) {
            rank.then(Commands.literal(r.name()).executes(ctx -> edit(ctx, d -> d.setRank(r))));
        }

        LiteralArgumentBuilder<CommandSourceStack> pistol = Commands.literal("pistol");
        for (String which : new String[]{"liz", "patty", "both"}) {
            pistol.then(Commands.literal(which)
                    .then(Commands.argument("value", IntegerArgumentType.integer(0, (int) KidBalance.PISTOL_MAX_HEALTH))
                            .executes(ctx -> {
                                int value = IntegerArgumentType.getInteger(ctx, "value");
                                return edit(ctx, d -> {
                                    if (!which.equals("patty")) d.setLizHealth(value);
                                    if (!which.equals("liz")) d.setPattyHealth(value);
                                });
                            })));
        }

        LiteralArgumentBuilder<CommandSourceStack> cooldown = Commands.literal("cooldown");
        for (Skill skill : Skill.values()) {
            cooldown.then(Commands.literal(skill.id())
                    .then(Commands.argument("ticks", IntegerArgumentType.integer(0, KidBalance.SKILL_COOLDOWN_LIMIT))
                            .executes(ctx -> edit(ctx, d -> d.setCooldown(skill, IntegerArgumentType.getInteger(ctx, "ticks"))))));
        }

        LiteralArgumentBuilder<CommandSourceStack> fire = Commands.literal("fire");
        for (Trigger trigger : Trigger.values()) {
            fire.then(Commands.literal(trigger.name().toLowerCase(Locale.ROOT)).executes(ctx -> fire(ctx, trigger)));
        }

        dispatcher.register(Commands.literal("dtk")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("show").executes(ctx -> show(ctx.getSource())))
                .then(Commands.literal("mana")
                        .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                .executes(ctx -> {
                                    int value = inRange(ctx, 0, KidBalance.manaCap());
                                    return edit(ctx, d -> d.setMana(value));
                                })))
                .then(Commands.literal("maxmana")
                        .then(Commands.argument("value", IntegerArgumentType.integer())
                                .executes(ctx -> {
                                    int value = inRange(ctx, KidBalance.baseMaxMana(), KidBalance.manaCap());
                                    return edit(ctx, d -> d.setMaxMana(value));
                                })))
                .then(rank)
                .then(Commands.literal("combo")
                        .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                .executes(ctx -> edit(ctx, d -> d.setCombo(IntegerArgumentType.getInteger(ctx, "value"))))))
                .then(Commands.literal("lines")
                        .then(Commands.argument("value", IntegerArgumentType.integer(0, KidBalance.MAX_SANZU_LINES))
                                .executes(ctx -> edit(ctx, d -> d.setSanzuLines(IntegerArgumentType.getInteger(ctx, "value"))))))
                .then(Commands.literal("symmetry")
                        .then(Commands.argument("value", IntegerArgumentType.integer(-100, 100))
                                .executes(ctx -> edit(ctx, d -> d.setSymmetry(IntegerArgumentType.getInteger(ctx, "value"))))))
                .then(pistol)
                .then(Commands.literal("meister")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(ctx -> edit(ctx, d -> d.setMeisterMode(BoolArgumentType.getBool(ctx, "value"))))))
                .then(Commands.literal("contracted")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(ctx -> edit(ctx, d -> d.setContracted(BoolArgumentType.getBool(ctx, "value"))))))
                .then(Commands.literal("config").executes(ctx -> showConfig(ctx.getSource())))
                .then(Commands.literal("cast")
                        .then(Commands.argument("slot", IntegerArgumentType.integer(1, Skill.values().length))
                                .executes(DtkCommand::cast)))
                .then(cooldown)
                .then(fire)
                .then(Commands.literal("pact").then(Commands.literal("give").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    return edit(ctx, d -> ShinigamiPact.give(player, d));
                })))
                .then(Commands.literal("cooldowns")
                        .then(Commands.literal("reset").executes(ctx -> edit(ctx, KidData::resetCooldowns))))
                .then(Commands.literal("reset").executes(ctx -> edit(ctx, d -> d.load(new KidData().save())))));
    }

    private static int edit(CommandContext<CommandSourceStack> ctx, Consumer<KidData> change) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        Optional<KidData> data = Platform.kidData(player);
        if (data.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("No Death the Kid data on this player."));
            return 0;
        }
        change.accept(data.get());
        KidSync.sync(player, data.get());
        return show(ctx.getSource());
    }

    /** The "value" argument, checked when run: commands are built before the world's config is loaded. */
    private static int inRange(CommandContext<CommandSourceStack> ctx, int min, int max) throws CommandSyntaxException {
        int value = IntegerArgumentType.getInteger(ctx, "value");
        if (value < min) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.integerTooLow().create(value, min);
        if (value > max) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.integerTooHigh().create(value, max);
        return value;
    }

    private static int showConfig(CommandSourceStack source) {
        String changed = ServerConfig.SETTINGS.all().stream()
                .filter(setting -> !setting.isDefault())
                .map(setting -> setting.name() + " " + setting.get() + " (default " + setting.defaultValue() + ")")
                .collect(Collectors.joining(" | "));
        source.sendSuccess(() -> Component.literal("Config " + (changed.isEmpty() ? "all defaults" : changed)), false);
        return 1;
    }

    /** Same server path as the skill key. Prints the result, then the data. */
    private static int cast(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        Skill skill = Skill.bySlot(IntegerArgumentType.getInteger(ctx, "slot")).orElseThrow();
        CastResult result = SkillCaster.cast(player, skill);
        ctx.getSource().sendSuccess(() -> Component.literal("Cast " + skill.id() + ": " + result.id()), false);
        show(ctx.getSource());
        return result == CastResult.SUCCESS ? 1 : 0;
    }

    /** Same server path as a click. Prints {@code refused}, {@code miss} or what was hit. */
    private static int fire(CommandContext<CommandSourceStack> ctx, Trigger trigger) throws CommandSyntaxException {
        Optional<Shooter.Hit> hit = Shooter.pull(ctx.getSource().getPlayerOrException(), trigger);
        String result = hit.map(Shooter.Hit::toString).orElse("refused");
        ctx.getSource().sendSuccess(() -> Component.literal("Fire " + trigger.name().toLowerCase(Locale.ROOT) + ": " + result), false);
        return hit.isPresent() ? 1 : 0;
    }

    private static int show(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<KidData> maybe = Platform.kidData(player);
        if (maybe.isEmpty()) {
            source.sendFailure(Component.literal("No Death the Kid data on this player."));
            return 0;
        }
        KidData d = maybe.get();
        String cooldowns = Arrays.stream(Skill.values())
                .map(skill -> skill.id() + " " + d.getCooldown(skill))
                .collect(Collectors.joining(" | ", "Cooldowns ", ""));
        String text = String.format(
                "Mana %.0f/%d | Souls %d | Sanzu %d/%d | Rank %s (combo %d) | Symmetry %.0f\n"
                        + "Liz %.0f%% | Patty %.0f%% | Meister %s | Contracted %s\n%s\nForm %s | Pact given %s",
                d.getMana(), d.getMaxMana(), d.getSoulsAbsorbed(), d.getSanzuLines(), KidBalance.MAX_SANZU_LINES,
                d.getRank(), d.getCombo(), d.getSymmetry(),
                d.getLizHealth(), d.getPattyHealth(), d.isMeisterMode() ? "on" : "off", d.isContracted() ? "yes" : "no", cooldowns,
                d.getForm().id(), d.isPactGiven() ? "yes" : "no");
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private DtkCommand() {}
}
