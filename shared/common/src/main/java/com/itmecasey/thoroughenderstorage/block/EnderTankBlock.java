package com.itmecasey.thoroughenderstorage.block;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.menu.EnderTankMenu;
import com.itmecasey.thoroughenderstorage.menu.MenuOpenData;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.storage.FrequencyFluidTank;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class EnderTankBlock extends AbstractEnderStorageBlock {
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    public EnderTankBlock(StorageTier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnderTankBlockEntity(pos, state);
    }

    @Override
    protected BlockState getUpgradedBlockState(StorageTier nextTier, BlockState current) {
        return ModRegistry.TANK_BLOCKS.get(nextTier).get().defaultBlockState()
                .setValue(FACING, current.getValue(FACING));
    }

    @Override
    protected InteractionResult onUseItem(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult commonResult = handleCommonItemUse(stack, state, level, pos, player, hit);
        if (commonResult != InteractionResult.PASS) {
            return commonResult;
        }

        // Bucket fill / drain interaction
        if (stack.getItem() instanceof BucketItem bucketItem) {
            return handleBucketInteraction(stack, bucketItem, level, pos, player, hand);
        }

        return openTankMenu(level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof EnderTankBlockEntity tankBe)) {
            return InteractionResult.PASS;
        }

        // Shift+Right-Click with empty hand on Tank -> open Config Screen directly
        if (player.isShiftKeyDown()) {
            if (level.isClientSide()) {
                VersionBridge.Holder.get().openConfigScreen(
                        pos,
                        tankBe.getScope(),
                        tankBe.getOwnerName(),
                        tankBe.getColorCode(),
                        true
                );
            }
            return InteractionResult.SUCCESS;
        }

        return openTankMenu(level, pos, player);
    }

    private InteractionResult handleBucketInteraction(ItemStack stack, BucketItem bucketItem, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResult.PASS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof EnderTankBlockEntity tankBe)) {
            return InteractionResult.PASS;
        }
        if (!tankBe.canAccess(sp)) {
            VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.no_access", tankBe.getScope().displayName()));
            return InteractionResult.FAIL;
        }

        FrequencyFluidTank tank = tankBe.getServerTank();
        if (tank == null) {
            return InteractionResult.FAIL;
        }

        if (stack.is(Items.BUCKET)) {
            // Drain 1000 mB into empty bucket
            Fluid stored = tank.getFluid();
            if (stored != Fluids.EMPTY && tank.getAmount() >= 1000) {
                ItemStack filledBucket = new ItemStack(stored.getBucket());
                if (!filledBucket.isEmpty()) {
                    tank.drain(1000, false);
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                        if (stack.isEmpty()) {
                            player.setItemInHand(hand, filledBucket);
                        } else if (!player.getInventory().add(filledBucket)) {
                            level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), filledBucket));
                        }
                    }
                    tankBe.syncToClients();
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                    return InteractionResult.SUCCESS;
                }
            }
        } else {
            // Fill 1000 mB from filled bucket
            Fluid bucketFluid = VersionBridge.Holder.get().getBucketFluid(bucketItem);
            // a bucket with an animal in it is not the bucket of its fluid
            if (bucketFluid != Fluids.EMPTY && bucketFluid.getBucket() == bucketItem && tank.fill(bucketFluid, 1000, tier, true) == 1000) {
                tank.fill(bucketFluid, 1000, tier, false);
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                tankBe.syncToClients();
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    private InteractionResult openTankMenu(Level level, BlockPos pos, Player player) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResult.PASS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof EnderTankBlockEntity tankBe)) {
            return InteractionResult.PASS;
        }
        if (!tankBe.canAccess(sp)) {
            VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.no_access", tankBe.getScope().displayName()));
            return InteractionResult.FAIL;
        }

        PlatformBridge.Holder.get().openMenu(sp, new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("block.thoroughenderstorage.ender_tank_" + tier.id());
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player p) {
                return new EnderTankMenu(containerId, playerInv, tankBe, pos);
            }
        }, new MenuOpenData(tier, pos));

        return InteractionResult.CONSUME;
    }
}
