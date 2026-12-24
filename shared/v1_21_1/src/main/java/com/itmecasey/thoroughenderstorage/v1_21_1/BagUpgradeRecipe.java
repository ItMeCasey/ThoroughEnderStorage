package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/** A shapeless recipe that keeps the bag's link and settings. Later Minecraft versions have one of their own. */
public final class BagUpgradeRecipe extends ShapelessRecipe {
    public static final RecipeSerializer<BagUpgradeRecipe> SERIALIZER = new RecipeSerializer<>() {
        private final MapCodec<BagUpgradeRecipe> codec = RecipeSerializer.SHAPELESS_RECIPE.codec().xmap(BagUpgradeRecipe::new, r -> r);
        private final StreamCodec<RegistryFriendlyByteBuf, BagUpgradeRecipe> streamCodec = RecipeSerializer.SHAPELESS_RECIPE.streamCodec().map(BagUpgradeRecipe::new, r -> r);

        @Override
        public MapCodec<BagUpgradeRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BagUpgradeRecipe> streamCodec() {
            return streamCodec;
        }
    };

    private BagUpgradeRecipe(ShapelessRecipe recipe) {
        super(recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        for (ItemStack stack : input.items()) {
            if (stack.getItem() instanceof EnderBagItem) {
                result.applyComponents(stack.getComponentsPatch());
            }
        }
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
