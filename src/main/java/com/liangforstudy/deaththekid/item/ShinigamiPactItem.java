package com.liangforstudy.deaththekid.item;

import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.weapon.ShinigamiPact;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/** Right-click to sign the contract: Liz and Patty join the player as pistols. */
public class ShinigamiPactItem extends Item {

    public ShinigamiPactItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);

        Optional<KidData> data = Platform.kidData(player);
        if (data.isEmpty() || !ShinigamiPact.sign(data.get())) {
            player.displayClientMessage(Component.translatable("message.deaththekid.pact.already"), true);
            return InteractionResultHolder.fail(stack);
        }
        stack.shrink(1);
        level.playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 1.0f);
        player.displayClientMessage(Component.translatable("message.deaththekid.pact.signed"), true);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.deaththekid.shinigami_pact"));
    }
}
