package com.xslrdv.xintech.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class FluidContainerSpecialRenderer implements SpecialModelRenderer<FluidStack> {

    private static final Identifier WHITE_TEXTURE =
        Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/misc/white.png");

    private static final float MIN_X = 4.02F / 16.0F;
    private static final float MAX_X = 11.98F / 16.0F;
    private static final float MIN_Z = 4.02F / 16.0F;
    private static final float MAX_Z = 11.98F / 16.0F;
    private static final float MIN_Y = 2.02F / 16.0F;
    private static final float MAX_Y = 13.98F / 16.0F;

    @Override
    public @Nullable FluidStack extractArgument(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(
            ModDataComponents.STORED_FLUID.get(),
            SimpleFluidContent.EMPTY
        );
        return content.isEmpty() ? FluidStack.EMPTY : content.copy();
    }

    @Override
    public void submit(
        @Nullable FluidStack fluid,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int light,
        int overlay,
        boolean hasFoil,
        int outlineColor
    ) {
        if (fluid == null || fluid.isEmpty() || fluid.getAmount() <= 0) {
            return;
        }

        float fillRatio = Math.clamp(
            (float) fluid.getAmount() / (float) FluidContainerBlockEntity.CAPACITY,
            0.0F,
            1.0F
        );
        float topY = MIN_Y + (MAX_Y - MIN_Y) * fillRatio;

        int argb = getFluidColor(fluid);
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        int fluidLight = fluid.is(Fluids.LAVA) ? 0x00F000F0 : light;

        submitNodeCollector.submitCustomGeometry(
            poseStack,
            RenderTypes.entityTranslucent(WHITE_TEXTURE),
            (pose, consumer) -> {
                Matrix4f mat = pose.pose();
                FluidContainerBlockEntityRenderer.drawFluidBox(
                    consumer, mat, MIN_X, MIN_Y, MIN_Z, MAX_X, topY, MAX_Z, r, g, b, a, fluidLight
                );
            }
        );
    }

    @Override
    public void getExtents(Consumer<Vector3fc> extents) {
        extents.accept(new Vector3f(MIN_X, MIN_Y, MIN_Z));
        extents.accept(new Vector3f(MAX_X, MAX_Y, MAX_Z));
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

    public record Unbaked() implements SpecialModelRenderer.Unbaked<FluidStack> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public @Nullable SpecialModelRenderer<FluidStack> bake(BakingContext context) {
            return new FluidContainerSpecialRenderer();
        }
    }
}
