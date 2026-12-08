package com.liangforstudy.deaththekid.network;

import com.liangforstudy.deaththekid.weapon.Trigger;
import net.minecraft.network.FriendlyByteBuf;

/** Client to server: a trigger was pulled ({@link Trigger} ordinal). The server aims, checks and hits. */
public record FirePacket(int trigger) {

    public FirePacket(Trigger trigger) {
        this(trigger.ordinal());
    }

    public static void encode(FirePacket packet, FriendlyByteBuf buf) {
        buf.writeByte(packet.trigger);
    }

    public static FirePacket decode(FriendlyByteBuf buf) {
        return new FirePacket(buf.readByte());
    }
}
