package com.liangforstudy.deaththekid.platform;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The mod's one network channel. Packets are plain classes with an encoder and decoder;
 * handlers always run on the receiving side's main thread.
 */
public interface PlatformNetwork {

    /**
     * Registers a client-to-server packet. {@code handler} gets the sending player.
     * {@code name} is a stable id (lowercase, e.g. {@code "toggle_meister_mode"}) for loaders that
     * identify packets by name; register in a fixed order, as loaders with numeric ids use that.
     */
    <T> void registerToServer(String name, Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder,
                              Function<FriendlyByteBuf, T> decoder, BiConsumer<T, ServerPlayer> handler);

    /**
     * Registers a server-to-client packet. {@code handler} only runs on a physical client, so it
     * may call client-only classes, but only from inside a lambda body (never a method reference
     * to a client class), or a dedicated server would load them.
     */
    <T> void registerToClient(String name, Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder,
                              Function<FriendlyByteBuf, T> decoder, Consumer<T> handler);

    /** Client only. */
    void sendToServer(Object packet);

    void sendToPlayer(ServerPlayer player, Object packet);

    /** Every player whose client tracks {@code entity}, not counting the entity itself. */
    void sendToTracking(Entity entity, Object packet);

    /** Every player tracking {@code entity}, plus the entity itself if it is a player. */
    void sendToTrackingAndSelf(Entity entity, Object packet);
}
