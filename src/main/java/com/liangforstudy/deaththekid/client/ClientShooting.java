package com.liangforstudy.deaththekid.client;

import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.network.FirePacket;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.weapon.PistolRules;
import com.liangforstudy.deaththekid.weapon.Pistols;
import com.liangforstudy.deaththekid.weapon.Trigger;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;

/** Turns clicks (or held buttons) into shots while the pistols are drawn. */
final class ClientShooting {

    /** Start of the client tick, before vanilla sees the clicks. */
    static void tick(Minecraft mc, LocalPlayer player) {
        if (mc.screen != null || !isAiming(player)) return;
        boolean left = take(mc.options.keyAttack);
        boolean right = take(mc.options.keyUse);
        if (!left && !right) return;
        Trigger trigger = left && right ? Trigger.BOTH : left ? Trigger.LEFT : Trigger.RIGHT;
        Platform.kidData(player).ifPresent(data -> pull(player, data, trigger));
    }

    static boolean isAiming(LocalPlayer player) {
        return player.isAlive() && !player.isSpectator() && Pistols.areDrawn(player);
    }

    private static void pull(LocalPlayer player, KidData data, Trigger trigger) {
        PistolRules.pull(trigger, data.getLizHealth() > 0, data.getPattyHealth() > 0, data.gun(), player.tickCount)
                .ifPresent(shot -> {
                    // The server aims with the last rotation it was sent: make that the current one.
                    player.connection.send(new ServerboundMovePlayerPacket.Rot(player.getYRot(), player.getXRot(), player.onGround()));
                    Platform.network().sendToServer(new FirePacket(trigger));
                    player.setXRot(Mth.clamp(player.getXRot() - (float) shot.recoil(), -90, 90));
                });
    }

    /** Pressed or held; uses up the clicks so vanilla doesn't attack or use with them. */
    private static boolean take(KeyMapping key) {
        boolean pressed = key.isDown();
        while (key.consumeClick()) pressed = true;
        return pressed;
    }

    private ClientShooting() {}
}
