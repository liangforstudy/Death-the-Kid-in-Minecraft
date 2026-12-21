package com.liangforstudy.deaththekid.platform.forge;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.command.DtkCommand;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.server.PlayerDataHooks;
import com.liangforstudy.deaththekid.server.SoulDrops;
import com.liangforstudy.deaththekid.weapon.Pistols;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/** Forge game-bus events on both sides, passed on to plain game-logic classes. */
@Mod.EventBusSubscriber(modid = DeathTheKid.MOD_ID)
public final class ForgeCommonEvents {

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            // No event.addListener(provider::invalidate) here: Forge invalidates the old
            // player's caps on death, and an invalidated LazyOptional can't be revived,
            // so onClone would find no data to copy and every value would reset.
            event.addCapability(DeathTheKid.id("kid_data"), new KidDataProvider());
        }
    }

    /** Copies data to the new player entity on respawn or when returning from the End. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        Platform.kidData(original).ifPresent(oldData ->
                Platform.kidData(event.getEntity()).ifPresent(newData ->
                        newData.copyFrom(oldData, event.isWasDeath())));
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PlayerDataHooks.onLogin(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PlayerDataHooks.onJoinedWorld(player);
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PlayerDataHooks.onJoinedWorld(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (event.player instanceof ServerPlayer player) PlayerDataHooks.onServerTick(player);
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        SoulDrops.rollDrop(event.getEntity(), event.getSource()).ifPresent(event.getDrops()::add);
    }

    /** A pistol never becomes an item on the ground: not thrown, not on death, not from a broken chest. */
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ItemEntity item && Pistols.isPistol(item.getItem())) event.setCanceled(true);
    }

    /** Pistols can't be put into item frames, on armor stands or given to mobs. */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (Pistols.isPistol(event.getItemStack())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (Pistols.isPistol(event.getItemStack())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        DtkCommand.register(event.getDispatcher());
    }

    private ForgeCommonEvents() {}
}
