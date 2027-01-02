package com.xslrdv.xintech.client.renderer;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xslrdv.xintech.block.container.ItemClusterBlock;
import com.xslrdv.xintech.block.container.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

public class ItemClusterBlockEntityRenderer implements BlockEntityRenderer<ItemClusterBlockEntity, ItemClusterRenderState> {
    private final ItemModelResolver itemModelResolver;
    private final Font font;

    public ItemClusterBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
        this.font = context.font();
    }

    @Override
    public ItemClusterRenderState createRenderState() {
        return new ItemClusterRenderState();
    }

    @Override
    public void extractRenderState(
        ItemClusterBlockEntity be,
        ItemClusterRenderState state,
        float partialTicks,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);

        ItemStack template = be.getStoredTemplate();
        int count = be.getStoredCount();

        state.storedCount = count;
        state.facing = be.getBlockState().getValue(ItemClusterBlock.FACING);

        if (be.getLevel() != null) {
            BlockPos frontPos = be.getBlockPos().relative(state.facing);
            int blockLight = be.getLevel().getBrightness(LightLayer.BLOCK, frontPos);
            int skyLight = be.getLevel().getBrightness(LightLayer.SKY, frontPos);
            state.lightCoords = (skyLight << 20) | (blockLight << 4);
        }

        if (!template.isEmpty() && count > 0) {
            state.isBlock = template.getItem() instanceof BlockItem;
            state.formattedCount = AmountFormatter.format(count);
            this.itemModelResolver.updateForTopItem(
                state.itemState,
                template,
                ItemDisplayContext.FIXED,
                be.getLevel(),
                null,
                0
            );
        } else {
            state.isBlock = false;
            state.formattedCount = "";
            state.itemState.clear();
        }
    }

    @Override
    public void submit(
        ItemClusterRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CameraRenderState cameraRenderState
    ) {
        if (state.storedCount <= 0 || state.itemState.isEmpty()) {
            return;
        }

        poseStack.pushPose();

        poseStack.translate(0.5D, 0.5D, 0.5D);

        float angle = switch (state.facing) {
            case NORTH -> 0.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };
        poseStack.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(angle)));

        poseStack.translate(0.0D, 0.0D, -0.501D);

        // Item
        poseStack.pushPose();
        if (state.isBlock) {
            poseStack.translate(0.0D, 0.15D, -0.025D);
            poseStack.scale(0.65F, 0.65F, 0.08F);
        } else {
            poseStack.translate(0.0D, 0.15D, -0.015D);
            poseStack.scale(0.45F, 0.45F, 0.06F);
        }
        poseStack.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(180.0F)));
        state.itemState.submit(
            poseStack,
            submitNodeCollector,
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            0
        );
        poseStack.popPose();

        // Text count
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.19D, -0.002D);
        poseStack.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(180.0F)));
        float scale = 0.022F;
        poseStack.scale(scale, -scale, scale);

        float textWidth = this.font.width(state.formattedCount);
        submitNodeCollector.submitText(
            poseStack,
            -textWidth / 2.0F,
            0.0F,
            Component.literal(state.formattedCount).getVisualOrderText(),
            false,
            Font.DisplayMode.NORMAL,
            state.lightCoords,
            0xFFFFFFFF,
            0,
            0
        );
        poseStack.popPose();

        poseStack.popPose();
    }
}
