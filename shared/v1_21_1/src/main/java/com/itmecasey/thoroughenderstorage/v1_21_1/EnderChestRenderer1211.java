package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.AbstractEnderStorageBlock;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.client.RenderBoxHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class EnderChestRenderer1211 implements BlockEntityRenderer<EnderChestBlockEntity> {

    public EnderChestRenderer1211(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(EnderChestBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(
                ModConstants.MOD_ID,
                "textures/entity/ender_chest_" + be.getTier().id() + ".png"
        );
        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(tex));
        Direction facing = be.getBlockState().hasProperty(AbstractEnderStorageBlock.FACING)
                ? be.getBlockState().getValue(AbstractEnderStorageBlock.FACING)
                : Direction.NORTH;

        poseStack.pushPose();
        RenderBoxHelper.applyFacingRotation(poseStack, facing);
        RenderBoxHelper.drawChestBase(poseStack, vc, packedLight, packedOverlay);

        float openAngle = be.getOpenAngle(partialTick);
        poseStack.pushPose();
        poseStack.translate(0.5, 9.5 / 16.0, 15.0 / 16.0);
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(openAngle * 90.0f)));
        poseStack.translate(-0.5, -9.5 / 16.0, -15.0 / 16.0);

        RenderBoxHelper.drawChestLid(poseStack, vc, be.getColorCode(), packedLight, packedOverlay);

        poseStack.popPose();
        poseStack.popPose();
    }
}
