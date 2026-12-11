package com.itmecasey.thoroughenderstorage.client;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import org.joml.Matrix4f;

/**
 * Draws Blockbench-aligned boxes with strict 1:1 texel density (1 block unit = 1/16th block = 1 texel).
 */
public final class RenderBoxHelper {
    private static final float S = 1.0f / 16.0f;
    private static final float TEX = 64.0f;

    private RenderBoxHelper() {}

    public static void applyFacingRotation(PoseStack poseStack, Direction facing) {
        poseStack.translate(0.5, 0.0, 0.5);
        float yaw = switch (facing) {
            case SOUTH -> 180f;
            case WEST -> 90f;
            case EAST -> -90f;
            default -> 0f;
        };
        poseStack.mulPose(new Matrix4f().rotation(com.mojang.math.Axis.YP.rotationDegrees(yaw)));
        poseStack.translate(-0.5, 0.0, -0.5);
    }

    public static void drawChestBase(PoseStack ps, VertexConsumer vc, int light, int overlay) {
        // 14x10x14 chest base at (1,0,1)-(15,10,15), side UV=(0,0), top UV=(16,0)
        drawPixelBox(ps, vc, 1, 0, 1, 15, 10, 15, 0, 0, 16, 0, 0xFFFFFFFF, light, overlay);
    }

    public static void drawChestLid(PoseStack ps, VertexConsumer vc, ColorCode code, int light, int overlay) {
        // 14x4x14 lid at (1,10,1)-(15,14,15), side UV=(0,10), top UV=(16,16)
        drawPixelBox(ps, vc, 1, 10, 1, 15, 14, 15, 0, 10, 16, 16, 0xFFFFFFFF, light, overlay);

        // 3 colored 2x2x1 gem latches at z=0..1, y=8..10, UV=(0,16)
        float[] xs = {4f, 7f, 10f};
        for (int i = 0; i < 3; i++) {
            int dyeRgb = 0xFF000000 | DyeColor.byId(code.slot(i)).getTextureDiffuseColor();
            drawPixelBox(ps, vc, xs[i], 8, 0, xs[i] + 2, 10, 1, 0, 16, 0, 16, dyeRgb, light, overlay);
        }
    }

    public static void drawTankFrame(PoseStack ps, VertexConsumer vc, ColorCode code, int light, int overlay) {
        // Bottom cap 12x2x12 at (2,0,2)-(14,2,14), side UV=(0,0), top UV=(16,0)
        drawPixelBox(ps, vc, 2, 0, 2, 14, 2, 14, 0, 0, 16, 0, 0xFFFFFFFF, light, overlay);
        // Top cap 12x2x12 at (2,14,2)-(14,16,14), side UV=(0,2), top UV=(16,16)
        drawPixelBox(ps, vc, 2, 14, 2, 14, 16, 14, 0, 2, 16, 16, 0xFFFFFFFF, light, overlay);

        // 4 corner pillars 2x12x2, side UV=(0,16), top UV=(4,16)
        drawPixelBox(ps, vc, 2, 2, 2, 4, 14, 4, 0, 16, 4, 16, 0xFFFFFFFF, light, overlay);
        drawPixelBox(ps, vc, 12, 2, 2, 14, 14, 4, 0, 16, 4, 16, 0xFFFFFFFF, light, overlay);
        drawPixelBox(ps, vc, 2, 2, 12, 4, 14, 14, 0, 16, 4, 16, 0xFFFFFFFF, light, overlay);
        drawPixelBox(ps, vc, 12, 2, 12, 14, 14, 14, 0, 16, 4, 16, 0xFFFFFFFF, light, overlay);

        // 3 colored 2x2x1 gems on front (z=1..2) and back (z=14..15), UV=(8,16)
        float[] xs = {4f, 7f, 10f};
        for (int i = 0; i < 3; i++) {
            int dyeRgb = 0xFF000000 | DyeColor.byId(code.slot(i)).getTextureDiffuseColor();
            drawPixelBox(ps, vc, xs[i], 14, 1, xs[i] + 2, 16, 2, 8, 16, 8, 16, dyeRgb, light, overlay);
            drawPixelBox(ps, vc, xs[i], 14, 14, xs[i] + 2, 16, 15, 8, 16, 8, 16, dyeRgb, light, overlay);
        }
    }

    public static void drawTankGlass(PoseStack ps, VertexConsumer vc, int light, int overlay) {
        // 10x12x10 glass chamber at (3,2,3)-(13,14,13), side UV=(32,0)
        drawPixelBox(ps, vc, 3, 2, 3, 13, 14, 13, 32, 0, 32, 0, 0xFFFFFFFF, light, overlay);
    }

    /**
     * Draws a fluid column using the actual Minecraft TextureAtlasSprite UVs at 1:1 texel density.
     */
    public static void drawFluidSpriteColumn(
            PoseStack ps, VertexConsumer vc,
            float fillRatio,
            float u0, float v0, float u1, float v1,
            int argb, int light, int overlay
    ) {
        if (fillRatio <= 0.001f) return;
        float x1 = 3.1f, z1 = 3.1f, x2 = 12.9f, z2 = 12.9f;
        float y1 = 2.1f;
        float h = 11.8f * fillRatio;
        float y2 = y1 + h;

        float minX = x1 * S, minY = y1 * S, minZ = z1 * S;
        float maxX = x2 * S, maxY = y2 * S, maxZ = z2 * S;
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;

        // Slice sprite proportionally so texels match world 16x16 scale (no stretching!)
        float du = u1 - u0;
        float dv = v1 - v0;
        float su1 = u0 + du * (3.1f / 16.0f);
        float su2 = u0 + du * (12.9f / 16.0f);
        float sv1 = v0;
        float sv2 = v0 + dv * (h / 16.0f);

        PoseStack.Pose pose = ps.last();
        Matrix4f m = pose.pose();

        quad(m, pose, vc, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, su1, sv2, su2, sv1, r, g, b, a, light, overlay, 0, 0, -1);
        quad(m, pose, vc, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, su1, sv2, su2, sv1, r, g, b, a, light, overlay, 0, 0, 1);
        quad(m, pose, vc, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, su1, sv2, su2, sv1, r, g, b, a, light, overlay, -1, 0, 0);
        quad(m, pose, vc, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, su1, sv2, su2, sv1, r, g, b, a, light, overlay, 1, 0, 0);
        // Top & bottom use horizontal slice
        float tv1 = v0 + dv * (3.1f / 16.0f);
        float tv2 = v0 + dv * (12.9f / 16.0f);
        quad(m, pose, vc, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ, su1, tv2, su2, tv1, r, g, b, a, light, overlay, 0, 1, 0);
        quad(m, pose, vc, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, su1, tv2, su2, tv1, r, g, b, a, light, overlay, 0, -1, 0);
    }

    /**
     * Draws a box where each face samples a UV rectangle matching its exact pixel width & height.
     */
    public static void drawPixelBox(
            PoseStack poseStack, VertexConsumer vc,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float sideU, float sideV,
            float topU, float topV,
            int argb, int light, int overlay
    ) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;

        float minX = x1 * S, minY = y1 * S, minZ = z1 * S;
        float maxX = x2 * S, maxY = y2 * S, maxZ = z2 * S;
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;

        float nsU1 = sideU / TEX, nsU2 = (sideU + dx) / TEX;
        float ewU1 = sideU / TEX, ewU2 = (sideU + dz) / TEX;
        float sV1 = sideV / TEX, sV2 = (sideV + dy) / TEX;

        float tU1 = topU / TEX, tU2 = (topU + dx) / TEX;
        float tV1 = topV / TEX, tV2 = (topV + dz) / TEX;

        PoseStack.Pose pose = poseStack.last();
        Matrix4f m = pose.pose();

        quad(m, pose, vc, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, nsU1, sV2, nsU2, sV1, r, g, b, a, light, overlay, 0, 0, -1);
        quad(m, pose, vc, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, nsU1, sV2, nsU2, sV1, r, g, b, a, light, overlay, 0, 0, 1);
        quad(m, pose, vc, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, ewU1, sV2, ewU2, sV1, r, g, b, a, light, overlay, -1, 0, 0);
        quad(m, pose, vc, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, ewU1, sV2, ewU2, sV1, r, g, b, a, light, overlay, 1, 0, 0);
        quad(m, pose, vc, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ, tU1, tV2, tU2, tV1, r, g, b, a, light, overlay, 0, 1, 0);
        quad(m, pose, vc, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, tU1, tV2, tU2, tV1, r, g, b, a, light, overlay, 0, -1, 0);
    }

    private static void quad(
            Matrix4f m, PoseStack.Pose pose, VertexConsumer vc,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float u1, float v1, float u2, float v2,
            int r, int g, int b, int a,
            int light, int overlay,
            float nx, float ny, float nz
    ) {
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(u1, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(u2, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(u2, v2).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(m, x4, y4, z4).setColor(r, g, b, a).setUv(u1, v2).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
