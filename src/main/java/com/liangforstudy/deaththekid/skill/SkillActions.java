package com.liangforstudy.deaththekid.skill;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

/** What each skill does on the server once its cast has been paid for. */
final class SkillActions {

    static Consumer<Player> of(Skill skill) {
        return switch (skill) {
            case SOUL_BURST -> SoulBurst::cast;
            // Replaced one by one in Phase F.
            case DEATH_SOMERSAULT, BEELZEBUB, DEATH_EAGLE, DEATH_CANNON -> player -> placeholder(player, skill);
        };
    }

    private static void placeholder(Player player, Skill skill) {
        player.displayClientMessage(Component.translatable("message.deaththekid.skill.placeholder",
                Component.translatable(skill.nameKey())), true);
    }

    private SkillActions() {}
}
