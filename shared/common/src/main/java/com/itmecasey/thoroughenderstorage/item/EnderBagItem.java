package com.itmecasey.thoroughenderstorage.item;

import com.itmecasey.thoroughenderstorage.block.AbstractEnderStorageBlockEntity;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.FrequencyKey;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import com.itmecasey.thoroughenderstorage.menu.MenuOpenData;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.storage.EnderStorageSavedData;
import com.itmecasey.thoroughenderstorage.storage.FrequencyItemInventory;
import com.itmecasey.thoroughenderstorage.version.PlatformBagItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class EnderBagItem extends PlatformBagItem {
    private final StorageTier tier;

    public EnderBagItem(StorageTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public StorageTier getTier() {
        return tier;
    }

    public static void syncToBlockEntity(ItemStack bagStack, AbstractEnderStorageBlockEntity be) {
        ColorCode code = be.getColorCode();
        CustomData.update(DataComponents.CUSTOM_DATA, bagStack, tag -> {
            tag.putBoolean("Synced", true);
            tag.putString("Scope", be.getScope().id());
            tag.putString("OwnerId", be.getOwnerId());
            tag.putString("OwnerName", be.getOwnerName());
            tag.putInt("ColorCode", code.pack());
        });
        VersionBridge.Holder.get().setBagTintColors(
                bagStack,
                0xFF000000 | DyeColor.byId(code.slot0()).getTextureDiffuseColor(),
                0xFF000000 | DyeColor.byId(code.slot1()).getTextureDiffuseColor(),
                0xFF000000 | DyeColor.byId(code.slot2()).getTextureDiffuseColor()
        );
    }

    public static FrequencyKey readSyncedFrequency(ItemStack bagStack) {
        CustomData data = bagStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return new FrequencyKey(StorageScope.PUBLIC, "", ColorCode.DEFAULT);
        }
        CompoundTag tag = data.copyTag();
        VersionBridge vb = VersionBridge.Holder.get();
        String scopeStr = vb.readTagString(tag, "Scope");
        StorageScope scope = scopeStr.isEmpty() ? StorageScope.PUBLIC : StorageScope.byId(scopeStr);
        String ownerId = vb.readTagString(tag, "OwnerId");
        ColorCode code = ColorCode.unpack(vb.readTagInt(tag, "ColorCode"));
        return new FrequencyKey(scope, ownerId, code);
    }

    public static ColorCode readSyncedCode(ItemStack bagStack) {
        CustomData data = bagStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return ColorCode.DEFAULT;
        return ColorCode.unpack(VersionBridge.Holder.get().readTagInt(data.copyTag(), "ColorCode"));
    }

    public static boolean isAutoPickup(ItemStack bagStack) {
        CustomData data = bagStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        return VersionBridge.Holder.get().readTagInt(data.copyTag(), "AutoPickup") == 1;
    }

    public static void setAutoPickup(ItemStack bagStack, boolean enabled) {
        CustomData.update(DataComponents.CUSTOM_DATA, bagStack, tag -> tag.putInt("AutoPickup", enabled ? 1 : 0));
    }

    public static boolean isSynced(ItemStack bagStack) {
        CustomData data = bagStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        return !VersionBridge.Holder.get().readTagString(data.copyTag(), "Scope").isEmpty();
    }

    /**
     * Attempts to route a picked-up ItemStack into any synced Auto-Pickup Ender Bag in the player's inventory.
     * Returns true if the entire stack was absorbed into the bag.
     */
    public static boolean tryAutoPickup(ServerPlayer player, ItemStack pickedStack) {
        if (pickedStack.isEmpty()) return false;
        String uuid = player.getUUID().toString();
        String teamId = PlatformBridge.Holder.get().getTeamId(player);
        boolean isOp = VersionBridge.Holder.get().isOp(player);
        ServerLevel level = (ServerLevel) player.level();

        int invSize = player.getInventory().getContainerSize();
        for (int i = 0; i < invSize && !pickedStack.isEmpty(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (!(invStack.getItem() instanceof EnderBagItem bagItem) || !isSynced(invStack) || !isAutoPickup(invStack)) {
                continue;
            }
            FrequencyKey key = readSyncedFrequency(invStack);
            if (!key.canAccess(uuid, teamId, isOp)) {
                continue;
            }
            var view = EnderStorageSavedData.get(level).getOrCreateChest(key).view(bagItem.getTier());
            int slots = view.getContainerSize();
            if (pickedStack.isStackable()) {
                for (int s = 0; s < slots && !pickedStack.isEmpty(); s++) {
                    ItemStack existing = view.getItem(s);
                    if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(pickedStack, existing)) {
                        int max = Math.min(view.getMaxStackSize(), existing.getMaxStackSize());
                        int add = Math.min(pickedStack.getCount(), max - existing.getCount());
                        if (add > 0) {
                            existing.grow(add);
                            pickedStack.shrink(add);
                            view.setChanged();
                        }
                    }
                }
            }
            for (int s = 0; s < slots && !pickedStack.isEmpty(); s++) {
                if (view.getItem(s).isEmpty()) {
                    int max = Math.min(view.getMaxStackSize(), pickedStack.getMaxStackSize());
                    int place = Math.min(pickedStack.getCount(), max);
                    view.setItem(s, pickedStack.split(place));
                }
            }
        }
        return pickedStack.isEmpty();
    }

    /** Shift+Right-Click on an Ender Chest links the bag to it. Minecraft asks the item, not the block, while the player sneaks. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player == null || !player.isShiftKeyDown() || !(level.getBlockEntity(pos) instanceof EnderChestBlockEntity chest)) {
            return super.useOn(context);
        }
        if (player instanceof ServerPlayer sp) {
            if (!chest.canAccess(sp)) {
                VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.no_access", chest.getScope().displayName()));
                return InteractionResult.FAIL;
            }
            syncToBlockEntity(context.getItemInHand(), chest);
            level.playSound(null, pos, SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 0.7f, 1.3f);
            ColorCode code = chest.getColorCode();
            VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.bag_synced",
                    chest.getScope().displayName(), code.slot0(), code.slot1(), code.slot2()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult onUseBag(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (level.isClientSide()) {
                CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                String ownerName = data != null ? VersionBridge.Holder.get().readTagString(data.copyTag(), "OwnerName") : "";
                FrequencyKey key = readSyncedFrequency(stack);
                VersionBridge.Holder.get().openBagSettingsScreen(isAutoPickup(stack), key.scope(), ownerName, key.code());
            }
            return InteractionResult.SUCCESS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResult.PASS;
        }

        FrequencyKey key = readSyncedFrequency(stack);
        boolean isOp = VersionBridge.Holder.get().isOp(sp);
        String teamId = PlatformBridge.Holder.get().getTeamId(sp);
        if (!key.canAccess(sp.getUUID().toString(), teamId, isOp)) {
            VersionBridge.Holder.get().sendActionBar(sp, Component.translatable("message.thoroughenderstorage.no_access", key.scope().displayName()));
            return InteractionResult.FAIL;
        }

        FrequencyItemInventory inv = EnderStorageSavedData.get((ServerLevel) level).getOrCreateChest(key);
        var view = inv.view(tier);

        level.playSound(null, sp.blockPosition(), SoundEvents.ENDER_CHEST_OPEN, SoundSource.PLAYERS, 0.5f, 1.1f);
        PlatformBridge.Holder.get().openMenu(sp, new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("item.thoroughenderstorage.ender_bag_" + tier.id());
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player p) {
                return new EnderChestMenu(containerId, playerInv, view, tier, BlockPos.ZERO, null);
            }
        }, new MenuOpenData(tier, BlockPos.ZERO));

        return InteractionResult.CONSUME;
    }

    @Override
    protected void addTooltipLines(ItemStack stack, Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("tooltip.thoroughenderstorage.tier", tier.level(), tier.displayName())
                .withStyle(ChatFormatting.AQUA));
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            VersionBridge vb = VersionBridge.Holder.get();
            String scopeStr = vb.readTagString(tag, "Scope");
            if (!scopeStr.isEmpty()) {
                StorageScope scope = StorageScope.byId(scopeStr);
                String ownerName = vb.readTagString(tag, "OwnerName");
                ColorCode code = ColorCode.unpack(vb.readTagInt(tag, "ColorCode"));
                tooltip.accept(Component.translatable("tooltip.thoroughenderstorage.scope",
                                scope.displayName() + (ownerName.isEmpty() ? "" : " (" + ownerName + ")"))
                        .withStyle(ChatFormatting.GRAY));
                tooltip.accept(Component.translatable("tooltip.thoroughenderstorage.code",
                                DyeColor.byId(code.slot0()).getName(),
                                DyeColor.byId(code.slot1()).getName(),
                                DyeColor.byId(code.slot2()).getName())
                        .withStyle(ChatFormatting.YELLOW));
                tooltip.accept(Component.literal("Auto-Pickup: " + (isAutoPickup(stack) ? "ON" : "OFF"))
                        .withStyle(isAutoPickup(stack) ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
                return;
            }
        }
        tooltip.accept(Component.translatable("tooltip.thoroughenderstorage.unsynced")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
