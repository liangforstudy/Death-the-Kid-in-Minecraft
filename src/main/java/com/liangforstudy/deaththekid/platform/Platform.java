package com.liangforstudy.deaththekid.platform;

import com.liangforstudy.deaththekid.data.KidData;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;
import java.util.Optional;

/**
 * The loader services the game logic uses (docs/spec.md, Phase C2). The loader's entry point
 * installs its implementations once, before any content class is loaded; everything outside
 * {@code platform/<loader>/} talks to the loader only through here.
 */
public final class Platform {
    private static PlatformNetwork network;
    private static PlatformRegistry registry;
    private static PlayerDataAccess playerData;

    public static void install(PlatformNetwork network, PlatformRegistry registry, PlayerDataAccess playerData) {
        if (Platform.network != null) throw new IllegalStateException("Platform already installed");
        Platform.network = Objects.requireNonNull(network);
        Platform.registry = Objects.requireNonNull(registry);
        Platform.playerData = Objects.requireNonNull(playerData);
    }

    public static PlatformNetwork network() {
        return require(network);
    }

    public static PlatformRegistry registry() {
        return require(registry);
    }

    public static PlayerDataAccess playerData() {
        return require(playerData);
    }

    /** Shortcut for {@code playerData().get(player)}. */
    public static Optional<KidData> kidData(Player player) {
        return playerData().get(player);
    }

    private static <T> T require(T service) {
        if (service == null) throw new IllegalStateException("Platform not installed yet (the loader entry point must run first)");
        return service;
    }

    private Platform() {}
}
