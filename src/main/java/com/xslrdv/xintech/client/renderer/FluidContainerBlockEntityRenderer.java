package com.xslrdv.xintech.client.renderer;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidContainerBlockEntityRenderer implements BlockEntityRenderer<FluidContainerBlockEntity, FluidContainerRenderState> {

    private static final float MIN_X = 4.02F / 16.0F;
    private static final float MAX_X = 11.98F / 16.0F;
    private static final float MIN_Z = 4.02F / 16.0F;
    private static final float MAX_Z = 11.98F / 16.0F;
    private static final float MIN_Y = 2.02F / 16.0F;
    private static final float MAX_Y = 13.98F / 16.0F;

    private static final Identifier WHITE_TEXTURE =
        Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/misc/white.png");

    public FluidContainerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public FluidContainerRenderState createRenderState() {
        return new FluidContainerRenderState();
    }

    @Override
    public void extractRenderState(
        FluidContainerBlockEntity be,
        FluidContainerRenderState state,
        float partialTicks,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
        FluidStack fluid = be.getFluid();
        state.fluid = fluid;
        state.amount = fluid.getAmount();
        state.capacity = FluidContainerBlockEntity.CAPACITY;
    }

    @Override
    public void submit(
        FluidContainerRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CameraRenderState cameraRenderState
    ) {
        if (state.fluid.isEmpty() || state.amount <= 0 || state.capacity <= 0) {
            return;
        }

        float fillRatio = Math.clamp((float) state.amount / (float) state.capacity, 0.0F, 1.0F);
        float topY = MIN_Y + (MAX_Y - MIN_Y) * fillRatio;

        int argb = getFluidColor(state.fluid);
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        int light = state.fluid.is(Fluids.LAVA) ? 0x00F000F0 : state.lightCoords;

        submitNodeCollector.submitCustomGeometry(
            poseStack,
            RenderTypes.entityTranslucent(WHITE_TEXTURE),
            (pose, consumer) -> {
                Matrix4f mat = pose.pose();
                drawFluidBox(consumer, mat, MIN_X, MIN_Y, MIN_Z, MAX_X, topY, MAX_Z, r, g, b, a, light);
            }
        );
    }

    public static void drawFluidBox(
        VertexConsumer consumer,
        Matrix4f mat,
        float x0, float y0, float z0,
        float x1, float y1, float z1,
        int r, int g, int b, int a,
        int light
    ) {
        // UP
        vertex(consumer, mat, x0, y1, z0, 0.0F, 0.0F, r, g, b, a, light, 0, 1, 0);
        vertex(consumer, mat, x0, y1, z1, 0.0F, 1.0F, r, g, b, a, light, 0, 1, 0);
        vertex(consumer, mat, x1, y1, z1, 1.0F, 1.0F, r, g, b, a, light, 0, 1, 0);
        vertex(consumer, mat, x1, y1, z0, 1.0F, 0.0F, r, g, b, a, light, 0, 1, 0);

        // DOWN
        vertex(consumer, mat, x0, y0, z1, 0.0F, 1.0F, r, g, b, a, light, 0, -1, 0);
        vertex(consumer, mat, x0, y0, z0, 0.0F, 0.0F, r, g, b, a, light, 0, -1, 0);
        vertex(consumer, mat, x1, y0, z0, 1.0F, 0.0F, r, g, b, a, light, 0, -1, 0);
        vertex(consumer, mat, x1, y0, z1, 1.0F, 1.0F, r, g, b, a, light, 0, -1, 0);

        // NORTH, -Z
        vertex(consumer, mat, x1, y0, z0, 0.0F, 1.0F, r, g, b, a, light, 0, 0, -1);
        vertex(consumer, mat, x0, y0, z0, 1.0F, 1.0F, r, g, b, a, light, 0, 0, -1);
        vertex(consumer, mat, x0, y1, z0, 1.0F, 0.0F, r, g, b, a, light, 0, 0, -1);
        vertex(consumer, mat, x1, y1, z0, 0.0F, 0.0F, r, g, b, a, light, 0, 0, -1);

        // SOUTH, +Z
        vertex(consumer, mat, x0, y0, z1, 0.0F, 1.0F, r, g, b, a, light, 0, 0, 1);
        vertex(consumer, mat, x1, y0, z1, 1.0F, 1.0F, r, g, b, a, light, 0, 0, 1);
        vertex(consumer, mat, x1, y1, z1, 1.0F, 0.0F, r, g, b, a, light, 0, 0, 1);
        vertex(consumer, mat, x0, y1, z1, 0.0F, 0.0F, r, g, b, a, light, 0, 0, 1);

        // WEST, -X
        vertex(consumer, mat, x0, y0, z0, 0.0F, 1.0F, r, g, b, a, light, -1, 0, 0);
        vertex(consumer, mat, x0, y0, z1, 1.0F, 1.0F, r, g, b, a, light, -1, 0, 0);
        vertex(consumer, mat, x0, y1, z1, 1.0F, 0.0F, r, g, b, a, light, -1, 0, 0);
        vertex(consumer, mat, x0, y1, z0, 0.0F, 0.0F, r, g, b, a, light, -1, 0, 0);

        // EAST, +X
        vertex(consumer, mat, x1, y0, z1, 0.0F, 1.0F, r, g, b, a, light, 1, 0, 0);
        vertex(consumer, mat, x1, y0, z0, 1.0F, 1.0F, r, g, b, a, light, 1, 0, 0);
        vertex(consumer, mat, x1, y1, z0, 1.0F, 0.0F, r, g, b, a, light, 1, 0, 0);
        vertex(consumer, mat, x1, y1, z1, 0.0F, 0.0F, r, g, b, a, light, 1, 0, 0);
    }

    private static void vertex(
        VertexConsumer consumer,
        Matrix4f mat,
        float x, float y, float z,
        float u, float v,
        int r, int g, int b, int a,
        int light,
        float nx, float ny, float nz
    ) {
        consumer.addVertex(mat, x, y, z)
            .setColor(r, g, b, a)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(nx, ny, nz);
    }

    private static int getFluidColor(FluidStack fluid) {
        if (fluid.is(Fluids.WATER)) {
            return 0xCC3F76E4;
        }
        if (fluid.is(Fluids.LAVA)) {
            return 0xE6D95B16;
        }
        if (fluid.is(NeoForgeMod.MILK.get())) {
            return 0xE6F5F5F5;
        }
        return 0xCCE0E0E0;
    }
}
