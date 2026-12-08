package com.liangforstudy.deaththekid.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Liz or Patty in pistol form. Shooting is in {@code weapon/}; the item only exists while contracted. */
public class PistolItem extends Item {
    private final String usageKey;

    public PistolItem(String usageKey, Properties properties) {
        super(properties);
        this.usageKey = usageKey;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    /** Not into shulker boxes. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(usageKey));
        tooltip.add(Component.translatable("tooltip.deaththekid.pistol.dual"));
    }
}
