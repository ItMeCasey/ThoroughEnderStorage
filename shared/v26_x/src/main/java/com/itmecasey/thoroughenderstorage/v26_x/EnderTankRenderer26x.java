package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.AbstractEnderStorageBlock;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.client.RenderBoxHelper;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EnderTankRenderer26x implements BlockEntityRenderer<EnderTankBlockEntity, EnderTankRenderer26x.State> {

    public EnderTankRenderer26x(BlockEntityRendererProvider.Context ctx) {}

    public static final class State extends BlockEntityRenderState {
        public StorageTier tier = StorageTier.BASIC;
        public Direction facing = Direction.NORTH;
        public ColorCode code = ColorCode.DEFAULT;
        public Fluid fluid = Fluids.EMPTY;
        public float fillRatio = 0f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EnderTankBlockEntity be, State state, float partialTick, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderState.extractBase(be, state, crumbling);
        state.tier = be.getTier();
        state.facing = be.getBlockState().hasProperty(AbstractEnderStorageBlock.FACING)
                ? be.getBlockState().getValue(AbstractEnderStorageBlock.FACING)
                : Direction.NORTH;
        state.code = be.getColorCode();
        state.fluid = be.getRenderedFluid();
        state.fillRatio = be.getFillRatio();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Identifier tex = Identifier.fromNamespaceAndPath(
                ModConstants.MOD_ID,
                "textures/entity/ender_tank_" + state.tier.id() + ".png"
        );
        int light = state.lightCoords;
        int overlay = OverlayTexture.NO_OVERLAY;

        poseStack.pushPose();
        RenderBoxHelper.applyFacingRotation(poseStack, state.facing);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(tex), (pose, vc) -> {
            PoseStack tmp = new PoseStack();
            tmp.last().pose().set(pose.pose());
            tmp.last().normal().set(pose.normal());
            RenderBoxHelper.drawTankFrame(tmp, vc, state.code, light, overlay);
        });

        if (state.fluid != Fluids.EMPTY && state.fillRatio > 0.001f) {
            PlatformBridge pb = PlatformBridge.Holder.get();
            TextureAtlasSprite sprite = pb.getFluidSprite(state.fluid);
            if (sprite != null) {
                int fluidColor = pb.getFluidTint(state.fluid);
                int fluidLight = pb.isFluidGlowing(state.fluid) ? 0x00F000F0 : light;

                collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (pose, vc) -> {
                    PoseStack tmp = new PoseStack();
                    tmp.last().pose().set(pose.pose());
                    tmp.last().normal().set(pose.normal());
                    RenderBoxHelper.drawFluidSpriteColumn(
                            tmp, vc, state.fillRatio,
                            sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(),
                            fluidColor, fluidLight, overlay
                    );
                });
            }
        }

        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(tex), (pose, vc) -> {
            PoseStack tmp = new PoseStack();
            tmp.last().pose().set(pose.pose());
            tmp.last().normal().set(pose.normal());
            RenderBoxHelper.drawTankGlass(tmp, vc, light, overlay);
        });

        poseStack.popPose();
    }
}
