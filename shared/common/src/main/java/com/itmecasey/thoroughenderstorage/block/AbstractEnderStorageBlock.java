package com.itmecasey.thoroughenderstorage.block;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.item.TierUpgradeItem;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.version.PlatformStorageBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractEnderStorageBlock extends PlatformStorageBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    protected final StorageTier tier;

    protected AbstractEnderStorageBlock(StorageTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public StorageTier getTier() {
        return tier;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(
            BlockEntityType<A> serverType,
            BlockEntityType<E> clientType,
            BlockEntityTicker<? super E> ticker
    ) {
        return clientType == serverType ? (BlockEntityTicker<A>) ticker : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && placer instanceof ServerPlayer serverPlayer) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AbstractEnderStorageBlockEntity storageBe) {
                storageBe.setPlacedBy(serverPlayer);
            }
        }
    }

    protected abstract BlockState getUpgradedBlockState(StorageTier nextTier, BlockState current);

    protected InteractionResult handleCommonItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof AbstractEnderStorageBlockEntity storageBe)) {
            return InteractionResult.PASS;
        }

        // 1. Check access on server
        if (!level.isClientSide() && player instanceof ServerPlayer sp && !storageBe.canAccess(sp)) {
            VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.no_access", storageBe.getScope().displayName()));
            return InteractionResult.FAIL;
        }

        // 2. Dye click -> set one of the 3 color slots
        if (stack.getItem() instanceof DyeItem) {
            if (!level.isClientSide()) {
                int slot = determineColorSlot(hit, pos, state.getValue(FACING));
                storageBe.setColorSlot(slot, VersionBridge.Holder.get().getDyeColorId(stack));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }

        // 3. In-world Tier Upgrade item
        if (stack.getItem() instanceof TierUpgradeItem upgradeItem) {
            StorageTier nextTier = tier.nextTier();
            if (nextTier != null && upgradeItem.getTargetTier() == nextTier) {
                if (!level.isClientSide()) {
                    BlockState newState = getUpgradedBlockState(nextTier, state);
                    // Preserve frequency data across block replacement
                    var savedScope = storageBe.getScope();
                    var savedOwnerId = storageBe.getOwnerId();
                    var savedOwnerName = storageBe.getOwnerName();
                    var savedCode = storageBe.getColorCode();

                    level.setBlock(pos, newState, Block.UPDATE_ALL);
                    if (level.getBlockEntity(pos) instanceof AbstractEnderStorageBlockEntity newBe) {
                        newBe.loadPreserved(savedScope, savedOwnerId, savedOwnerName, savedCode);
                    }
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7f, 1.2f);
                    if (player instanceof ServerPlayer sp) {
                        VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.upgraded", nextTier.displayName()));
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    protected static int determineColorSlot(BlockHitResult hit, BlockPos pos, Direction facing) {
        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        double u = switch (facing) {
            case NORTH -> 1.0 - local.x;
            case SOUTH -> local.x;
            case WEST -> local.z;
            case EAST -> 1.0 - local.z;
            default -> local.x;
        };
        if (u < 0.37) return 0;
        if (u > 0.63) return 2;
        return 1;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AbstractEnderStorageBlockEntity storageBe && !storageBe.canAccess(sp)) {
                VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.no_access", storageBe.getScope().displayName()));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
