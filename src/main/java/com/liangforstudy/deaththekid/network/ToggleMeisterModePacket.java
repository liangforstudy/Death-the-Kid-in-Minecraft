package com.liangforstudy.deaththekid.network;

import net.minecraft.network.FriendlyByteBuf;

/** Client to server: the player pressed the Meister Mode key. Carries no data; the server decides. */
public record ToggleMeisterModePacket() {

    public static void encode(ToggleMeisterModePacket packet, FriendlyByteBuf buf) {}

    public static ToggleMeisterModePacket decode(FriendlyByteBuf buf) {
        return new ToggleMeisterModePacket();
    }
}
