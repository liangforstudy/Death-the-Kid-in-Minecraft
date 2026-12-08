package com.liangforstudy.deaththekid.network;

import com.liangforstudy.deaththekid.skill.Skill;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Server to client: ticks left per skill, in slot order. Sent when a cooldown is set, not every
 * tick; the client counts down by itself.
 */
public record SkillCooldownsPacket(int[] ticks) {

    public static void encode(SkillCooldownsPacket packet, FriendlyByteBuf buf) {
        buf.writeVarIntArray(packet.ticks);
    }

    public static SkillCooldownsPacket decode(FriendlyByteBuf buf) {
        return new SkillCooldownsPacket(buf.readVarIntArray(Skill.values().length));
    }
}
