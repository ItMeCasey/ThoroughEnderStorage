package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.AbstractEnderStorageBlock;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.client.RenderBoxHelper;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class EnderTankRenderer1211 implements BlockEntityRenderer<EnderTankBlockEntity> {

    public EnderTankRenderer1211(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(EnderTankBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(
                ModConstants.MOD_ID,
                "textures/entity/ender_tank_" + be.getTier().id() + ".png"
        );
        Direction facing = be.getBlockState().hasProperty(AbstractEnderStorageBlock.FACING)
                ? be.getBlockState().getValue(AbstractEnderStorageBlock.FACING)
                : Direction.NORTH;

        poseStack.pushPose();
        RenderBoxHelper.applyFacingRotation(poseStack, facing);

        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(tex));
        RenderBoxHelper.drawTankFrame(poseStack, vc, be.getColorCode(), packedLight, packedOverlay);

        Fluid fluid = be.getRenderedFluid();
        float fillRatio = be.getFillRatio();
        if (fluid != Fluids.EMPTY && fillRatio > 0.001f) {
            PlatformBridge pb = PlatformBridge.Holder.get();
            TextureAtlasSprite sprite = pb.getFluidSprite(fluid);
            if (sprite != null) {
                int fluidColor = pb.getFluidTint(fluid);
                int fluidLight = pb.isFluidGlowing(fluid) ? LightTexture.FULL_BRIGHT : packedLight;
                VertexConsumer fluidVc = bufferSource.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
                RenderBoxHelper.drawFluidSpriteColumn(
                        poseStack, fluidVc, fillRatio,
                        sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(),
                        fluidColor, fluidLight, packedOverlay
                );
            }
        }

        VertexConsumer glassVc = bufferSource.getBuffer(RenderType.entityTranslucent(tex));
        RenderBoxHelper.drawTankGlass(poseStack, glassVc, packedLight, packedOverlay);

        poseStack.popPose();
    }
}
