package com.itmecasey.thoroughenderstorage.fabric.mixin;

import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityPickupMixin {

    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    public abstract boolean hasPickUpDelay();

    @Shadow
    private java.util.UUID target;

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void thoroughenderstorage$autoPickup(Player player, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer sp) || this.hasPickUpDelay() || this.target != null && !this.target.equals(player.getUUID())) {
            return;
        }
        ItemStack stack = this.getItem();
        if (stack.isEmpty()) {
            return;
        }
        if (EnderBagItem.tryAutoPickup(sp, stack)) {
            ((ItemEntity) (Object) this).discard();
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
            ci.cancel();
        }
    }
}
