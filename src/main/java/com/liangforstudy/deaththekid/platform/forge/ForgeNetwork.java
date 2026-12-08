package com.liangforstudy.deaththekid.platform.forge;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.platform.PlatformNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/** {@link PlatformNetwork} on one Forge SimpleChannel, {@code deaththekid:main}. Packet ids follow registration order. */
public final class ForgeNetwork implements PlatformNetwork {
    private final SimpleChannel channel;
    private int nextId = 0;

    public ForgeNetwork(String protocolVersion) {
        channel = NetworkRegistry.newSimpleChannel(DeathTheKid.id("main"),
                () -> protocolVersion, protocolVersion::equals, protocolVersion::equals);
    }

    @Override
    public <T> void registerToServer(String name, Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder,
                                     Function<FriendlyByteBuf, T> decoder, BiConsumer<T, ServerPlayer> handler) {
        channel.messageBuilder(type, nextId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(encoder)
                .decoder(decoder)
                .consumerMainThread((packet, context) -> {
                    ServerPlayer sender = context.get().getSender();
                    if (sender != null) handler.accept(packet, sender);
                })
                .add();
    }

    @Override
    public <T> void registerToClient(String name, Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder,
                                     Function<FriendlyByteBuf, T> decoder, Consumer<T> handler) {
        channel.messageBuilder(type, nextId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(encoder)
                .decoder(decoder)
                .consumerMainThread((packet, context) -> {
                    if (FMLEnvironment.dist.isClient()) handler.accept(packet);
                })
                .add();
    }

    @Override
    public void sendToServer(Object packet) {
        channel.sendToServer(packet);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, Object packet) {
        channel.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @Override
    public void sendToTracking(Entity entity, Object packet) {
        channel.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), packet);
    }

    @Override
    public void sendToTrackingAndSelf(Entity entity, Object packet) {
        channel.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet);
    }
}
