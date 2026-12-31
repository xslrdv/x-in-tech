package com.xslrdv.xintech.client.screen;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.client.tooltip.FurnaceGeneratorTooltip;
import com.xslrdv.xintech.menu.FurnaceGeneratorMenu;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FurnaceGeneratorScreen extends AbstractContainerScreen<FurnaceGeneratorMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/gui/furnace_generator.png");

    // Fire
    private static final int FIRE_X = 81;
    private static final int FIRE_Y = 48;
    private static final int FIRE_WIDTH = 14;
    private static final int FIRE_HEIGHT = 14;
    private static final int FIRE_TEX_U = 182;
    private static final int FIRE_TEX_V = 1;

    // Energy
    private static final int ENERGY_GAUGE_X = 164;
    private static final int ENERGY_GAUGE_Y = 18;
    private static final int ENERGY_GAUGE_WIDTH = 4;
    private static final int ENERGY_GAUGE_HEIGHT = 30;
    private static final int ENERGY_TEX_U = 177;
    private static final int ENERGY_TEX_V = 1;

    // Text FE/t
    private static final int GEN_TEXT_X = 40;
    private static final int GEN_TEXT_Y = 42;

    public FurnaceGeneratorScreen(FurnaceGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 168);
        this.titleLabelX = 8;
        this.titleLabelY = 7;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 75;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics) {
        graphics.blit(
            GuiPipeline.TEXTURED,
            TEXTURE,
            this.leftPos, this.topPos,
            0, 0,
            this.imageWidth, this.imageHeight,
            256, 256
        );

        extractVerticalGauge(
            graphics,
            this.leftPos + FIRE_X, this.topPos + FIRE_Y,
            FIRE_TEX_U, FIRE_TEX_V,
            FIRE_WIDTH, FIRE_HEIGHT,
            this.menu.getBurnTime(), this.menu.getMaxBurnTime()
        );

        extractVerticalGauge(
            graphics,
            this.leftPos + ENERGY_GAUGE_X, this.topPos + ENERGY_GAUGE_Y,
            ENERGY_TEX_U, ENERGY_TEX_V,
            ENERGY_GAUGE_WIDTH, ENERGY_GAUGE_HEIGHT,
            this.menu.getEnergyAmount(), this.menu.getEnergyCapacity()
        );

        extractGenerationText(graphics, this.leftPos, this.topPos);

        super.extractContents(graphics);
    }

    private void extractVerticalGauge(
            GuiGraphicsExtractor graphics,
            int x, int y,
            int texU, int texV,
            int width, int height,
            int amount, int capacity
    ) {
        if (amount <= 0 || capacity <= 0) {
            return;
        }

        int filledHeight = (int) Math.ceil((double) amount / capacity * height);
        filledHeight = Math.min(filledHeight, height);
        if (filledHeight <= 0) {
            return;
        }

        int yOffset = height - filledHeight;

        graphics.blit(
            GuiPipeline.TEXTURED,
            TEXTURE,
            x, y + yOffset,
            texU, texV + yOffset,
            width, filledHeight,
            256, 256
        );
    }

    private void extractGenerationText(GuiGraphicsExtractor graphics, int guiLeft, int guiTop) {
        int gen = this.menu.getCurrentGeneration();

        float scale = 0.75f;
        graphics.pose().pushMatrix();
        graphics.pose().translate(guiLeft + GEN_TEXT_X, guiTop + GEN_TEXT_Y);
        graphics.pose().scale(scale, scale);

        graphics.text(this.font, AmountFormatter.format(gen) + " FE/t", 0, 0, 0xFFAAAAAA, true);

        graphics.pose().popMatrix();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        if (this.menu.getCarried().isEmpty()) {
            int mouseX = graphics.mouseX();
            int mouseY = graphics.mouseY();

            if (this.isHovering(ENERGY_GAUGE_X, ENERGY_GAUGE_Y, ENERGY_GAUGE_WIDTH, ENERGY_GAUGE_HEIGHT, mouseX, mouseY)) {
                FurnaceGeneratorTooltip.renderEnergyBarTooltip(
                    graphics, this.font, this.menu.getEnergyAmount(), this.menu.getEnergyCapacity(), mouseX, mouseY
                );
            }
        }
    }
}
