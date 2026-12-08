package com.liangforstudy.deaththekid.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

/** Server to client: the full KidData of the receiving player. */
public record SyncKidDataPacket(CompoundTag data) {

    public static void encode(SyncKidDataPacket packet, FriendlyByteBuf buf) {
        buf.writeNbt(packet.data);
    }

    public static SyncKidDataPacket decode(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        return new SyncKidDataPacket(tag != null ? tag : new CompoundTag());
    }
}
