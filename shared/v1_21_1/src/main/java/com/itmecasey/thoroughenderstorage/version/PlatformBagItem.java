package com.itmecasey.thoroughenderstorage.version;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

public abstract class PlatformBagItem extends Item {

    protected PlatformBagItem(Properties properties) {
        super(properties);
    }

    protected abstract void addTooltipLines(ItemStack stack, Consumer<Component> tooltip);

    protected abstract InteractionResult onUseBag(Level level, Player player, InteractionHand hand);

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        InteractionResult res = onUseBag(level, player, hand);
        return new InteractionResultHolder<>(res, stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        addTooltipLines(stack, tooltipComponents::add);
    }
}
