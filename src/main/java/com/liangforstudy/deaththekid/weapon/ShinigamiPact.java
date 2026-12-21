package com.liangforstudy.deaththekid.weapon;

import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.WeaponForm;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The contract with Liz and Patty (docs/spec.md, Phase D). */
public final class ShinigamiPact {

    /** Login: every player without a contract gets one pact, once. */
    public static void giveOnFirstLogin(Player player) {
        Platform.kidData(player).ifPresent(data -> {
            if (!data.isPactGiven() && !data.isContracted()) give(player, data);
        });
    }

    public static void give(Player player, KidData data) {
        data.setPactGiven(true);
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.SHINIGAMI_PACT.get()));
    }

    /** Signs the contract. False, changing nothing, if Liz and Patty are already with the player. */
    public static boolean sign(KidData data) {
        if (data.isContracted() && data.getForm() != WeaponForm.NONE) return false;
        data.setContracted(true);
        data.setForm(WeaponForm.PISTOL); // the items appear on the next tick (Pistols.keepInPlace)
        return true;
    }

    private ShinigamiPact() {}
}
