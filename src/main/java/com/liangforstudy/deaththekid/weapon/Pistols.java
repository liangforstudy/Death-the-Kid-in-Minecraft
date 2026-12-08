package com.liangforstudy.deaththekid.weapon;

import com.liangforstudy.deaththekid.data.WeaponForm;
import com.liangforstudy.deaththekid.item.PistolItem;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Keeps the pistol items where they belong: in pistol form Liz is in hotbar slot 5 and Patty in
 * the off hand, and nowhere else; otherwise the player has none. Slot 5 is the centre of the
 * hotbar, so Liz never makes it asymmetric (Phase E). With another slot selected, tools and
 * food work as usual.
 */
public final class Pistols {
    /** Hotbar slot 5. */
    public static final int LIZ_SLOT = 4;
    public static final int PATTY_SLOT = Inventory.SLOT_OFFHAND;

    /** Both pistols are in the hands: clicks shoot. */
    public static boolean areDrawn(Player player) {
        return player.getMainHandItem().is(ModItems.LIZ_PISTOL.get()) && player.getOffhandItem().is(ModItems.PATTY_PISTOL.get());
    }

    public static boolean isPistol(ItemStack stack) {
        return stack.getItem() instanceof PistolItem;
    }

    /** Every server tick: undoes whatever moved, copied or removed a pistol. */
    public static void keepInPlace(Player player) {
        if (!player.isAlive()) return;
        boolean pistolForm = Platform.kidData(player).map(d -> d.getForm() == WeaponForm.PISTOL).orElse(false);
        Inventory inventory = player.getInventory();
        boolean changed = removeStrays(player, pistolForm);
        if (pistolForm) {
            changed |= place(player, inventory, LIZ_SLOT, ModItems.LIZ_PISTOL.get());
            changed |= place(player, inventory, PATTY_SLOT, ModItems.PATTY_PISTOL.get());
        }
        if (changed && player instanceof ServerPlayer serverPlayer) {
            // The client may have predicted the move, and an open container doesn't sync the off hand.
            serverPlayer.inventoryMenu.sendAllDataToRemote();
            if (serverPlayer.containerMenu != serverPlayer.inventoryMenu) serverPlayer.containerMenu.sendAllDataToRemote();
        }
    }

    private static boolean removeStrays(Player player, boolean pistolForm) {
        Inventory inventory = player.getInventory();
        boolean changed = false;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!isPistol(stack)) continue;
            boolean inPlace = pistolForm && (i == LIZ_SLOT && stack.is(ModItems.LIZ_PISTOL.get())
                    || i == PATTY_SLOT && stack.is(ModItems.PATTY_PISTOL.get()));
            if (inPlace) continue;
            inventory.setItem(i, ItemStack.EMPTY);
            changed = true;
        }
        if (isPistol(player.containerMenu.getCarried())) {
            player.containerMenu.setCarried(ItemStack.EMPTY);
            changed = true;
        }
        // Put into an open chest, crafting grid, ...
        for (Slot slot : player.containerMenu.slots) {
            if (slot.container != inventory && isPistol(slot.getItem())) {
                slot.set(ItemStack.EMPTY);
                changed = true;
            }
        }
        return changed;
    }

    private static boolean place(Player player, Inventory inventory, int slot, Item pistol) {
        ItemStack old = inventory.getItem(slot);
        if (old.is(pistol)) return false;
        inventory.setItem(slot, new ItemStack(pistol));
        if (!old.isEmpty() && !inventory.add(old)) player.drop(old, false);
        return true;
    }

    private Pistols() {}
}
