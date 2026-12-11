package com.itmecasey.thoroughenderstorage.block;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import com.itmecasey.thoroughenderstorage.menu.MenuOpenData;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class EnderChestBlock extends AbstractEnderStorageBlock {
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);

    public EnderChestBlock(StorageTier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnderChestBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide()
                ? createTickerHelper(type, ModRegistry.CHEST_BLOCK_ENTITY.get(), EnderChestBlockEntity::clientTick)
                : null;
    }

    @Override
    protected BlockState getUpgradedBlockState(StorageTier nextTier, BlockState current) {
        return ModRegistry.CHEST_BLOCKS.get(nextTier).get().defaultBlockState()
                .setValue(FACING, current.getValue(FACING));
    }

    @Override
    protected InteractionResult onUseItem(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // Shift+Right-Click with Ender Bag -> sync Bag to this Chest
        if (player.isShiftKeyDown() && stack.getItem() instanceof EnderBagItem) {
            if (!level.isClientSide() && player instanceof ServerPlayer sp) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof EnderChestBlockEntity chestBe) {
                    if (!chestBe.canAccess(sp)) {
                        VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.no_access", chestBe.getScope().displayName()));
                        return InteractionResult.FAIL;
                    }
                    EnderBagItem.syncToBlockEntity(stack, chestBe);
                    level.playSound(null, pos, SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 0.7f, 1.3f);
                    VersionBridge.Holder.get().sendActionBar(sp, Component.translatable(
                            "message.thoroughenderstorage.bag_synced",
                            chestBe.getScope().displayName(),
                            chestBe.getColorCode().slot0(),
                            chestBe.getColorCode().slot1(),
                            chestBe.getColorCode().slot2()
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        }

        InteractionResult commonResult = handleCommonItemUse(stack, state, level, pos, player, hit);
        if (commonResult != InteractionResult.PASS) {
            return commonResult;
        }

        return openChestMenu(level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return openChestMenu(level, pos, player);
    }

    private InteractionResult openChestMenu(Level level, BlockPos pos, Player player) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResult.PASS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof EnderChestBlockEntity chestBe)) {
            return InteractionResult.PASS;
        }
        if (!chestBe.canAccess(sp)) {
            VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.no_access", chestBe.getScope().displayName()));
            return InteractionResult.FAIL;
        }

        Container inv = chestBe.getTieredInventory();
        if (inv == null) {
            return InteractionResult.FAIL;
        }

        chestBe.onPlayerOpen();
        level.playSound(null, pos, SoundEvents.ENDER_CHEST_OPEN, SoundSource.BLOCKS, 0.5f, level.getRandom().nextFloat() * 0.1f + 0.9f);

        PlatformBridge.Holder.get().openMenu(sp, new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("block.thoroughenderstorage.ender_chest_" + tier.id());
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player p) {
                return new EnderChestMenu(containerId, playerInv, inv, tier, pos, chestBe);
            }
        }, new MenuOpenData(tier, pos));

        return InteractionResult.CONSUME;
    }
}
