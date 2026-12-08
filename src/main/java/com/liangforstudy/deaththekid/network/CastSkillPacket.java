package com.liangforstudy.deaththekid.network;

import net.minecraft.network.FriendlyByteBuf;

/** Client to server: the player pressed a skill key. Only the slot (1-5); the server checks everything. */
public record CastSkillPacket(int slot) {

    public static void encode(CastSkillPacket packet, FriendlyByteBuf buf) {
        buf.writeByte(packet.slot);
    }

    public static CastSkillPacket decode(FriendlyByteBuf buf) {
        return new CastSkillPacket(buf.readByte());
    }
}
