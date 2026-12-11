package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.AbstractEnderStorageBlock;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.client.RenderBoxHelper;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class EnderChestRenderer26x implements BlockEntityRenderer<EnderChestBlockEntity, EnderChestRenderer26x.State> {

    public EnderChestRenderer26x(BlockEntityRendererProvider.Context ctx) {}

    public static final class State extends BlockEntityRenderState {
        public StorageTier tier = StorageTier.BASIC;
        public Direction facing = Direction.NORTH;
        public ColorCode code = ColorCode.DEFAULT;
        public float openAngle = 0f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EnderChestBlockEntity be, State state, float partialTick, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderState.extractBase(be, state, crumbling);
        state.tier = be.getTier();
        state.facing = be.getBlockState().hasProperty(AbstractEnderStorageBlock.FACING)
                ? be.getBlockState().getValue(AbstractEnderStorageBlock.FACING)
                : Direction.NORTH;
        state.code = be.getColorCode();
        state.openAngle = be.getOpenAngle(partialTick);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Identifier tex = Identifier.fromNamespaceAndPath(
                ModConstants.MOD_ID,
                "textures/entity/ender_chest_" + state.tier.id() + ".png"
        );
        int light = state.lightCoords;
        int overlay = OverlayTexture.NO_OVERLAY;

        poseStack.pushPose();
        RenderBoxHelper.applyFacingRotation(poseStack, state.facing);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(tex), (pose, vc) -> {
            PoseStack tmp = new PoseStack();
            tmp.last().pose().set(pose.pose());
            tmp.last().normal().set(pose.normal());
            RenderBoxHelper.drawChestBase(tmp, vc, light, overlay);
        });

        poseStack.pushPose();
        poseStack.translate(0.5, 9.5 / 16.0, 15.0 / 16.0);
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(state.openAngle * 90.0f)));
        poseStack.translate(-0.5, -9.5 / 16.0, -15.0 / 16.0);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(tex), (pose, vc) -> {
            PoseStack tmp = new PoseStack();
            tmp.last().pose().set(pose.pose());
            tmp.last().normal().set(pose.normal());
            RenderBoxHelper.drawChestLid(tmp, vc, state.code, light, overlay);
        });

        poseStack.popPose();
        poseStack.popPose();
    }
}
