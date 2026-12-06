package com.liangforstudy.deaththekid.network;

import com.liangforstudy.deaththekid.server.MeisterModeHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client to server: the player pressed the Meister Mode key. Carries no data; the server decides. */
public record ToggleMeisterModePacket() {

    public static void encode(ToggleMeisterModePacket packet, FriendlyByteBuf buf) {}

    public static ToggleMeisterModePacket decode(FriendlyByteBuf buf) {
        return new ToggleMeisterModePacket();
    }

    public static void handle(ToggleMeisterModePacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer sender = context.get().getSender();
        if (sender != null) MeisterModeHandler.toggle(sender);
    }
}
