package com.itmecasey.thoroughenderstorage.version;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public abstract class PlatformBagItem extends Item {

    protected PlatformBagItem(Properties properties) {
        super(properties);
    }

    protected abstract void addTooltipLines(ItemStack stack, Consumer<Component> tooltip);

    protected abstract InteractionResult onUseBag(Level level, Player player, InteractionHand hand);

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return onUseBag(level, player, hand);
    }

    // Deprecated in favor of data components, but Minecraft only shows its own component types; this is still the hook for an item's own lines.
    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        addTooltipLines(stack, tooltipAdder);
    }
}
