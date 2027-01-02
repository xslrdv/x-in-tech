package com.xslrdv.xintech.client.screen;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.client.tooltip.EnergyContainerTooltip;
import com.xslrdv.xintech.menu.EnergyContainerMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class EnergyContainerScreen extends AbstractContainerScreen<EnergyContainerMenu> {
    private static final Identifier TEXTURE =
        Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/gui/energy_container.png");

    private static final int BAR_COUNT = 3;
    private static final int[] BAR_X = { 102, 80, 58 };
    private static final int BAR_Y = 19;
    private static final int BAR_WIDTH = 16;
    private static final int BAR_HEIGHT = 38;

    private static final int BAR_TEX_U = 177;
    private static final int BAR_TEX_V = 1;

    public EnergyContainerScreen(EnergyContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 156);
        this.titleLabelX = 8;
        this.titleLabelY = 7;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 63;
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

        int energy = this.menu.getEnergy();
        int capacity = this.menu.getEnergyCapacity();

        if (energy > 0 && capacity > 0) {
            int filledHeight = Math.max(1, (int) ((long) energy * BAR_HEIGHT / capacity));
            filledHeight = Math.min(filledHeight, BAR_HEIGHT);
            int yOffset = BAR_HEIGHT - filledHeight;

            for (int i = 0; i < BAR_COUNT; i++) {
                graphics.blit(
                    GuiPipeline.TEXTURED,
                    TEXTURE,
                    this.leftPos + BAR_X[i],
                    this.topPos + BAR_Y + yOffset,
                    BAR_TEX_U,
                    BAR_TEX_V + yOffset,
                    BAR_WIDTH,
                    filledHeight,
                    256, 256
                );
            }
        }

        super.extractContents(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        if (this.menu.getCarried().isEmpty()) {
            int mouseX = graphics.mouseX();
            int mouseY = graphics.mouseY();

            int totalX = BAR_X[BAR_COUNT - 1];
            int totalWidth = (BAR_X[0] + BAR_WIDTH) - BAR_X[BAR_COUNT - 1];

            if (this.isHovering(totalX, BAR_Y, totalWidth, BAR_HEIGHT, mouseX, mouseY)) {
                EnergyContainerTooltip.renderEnergyBarTooltip(
                    graphics,
                    this.font,
                    this.menu.getEnergy(),
                    this.menu.getEnergyCapacity(),
                    mouseX,
                    mouseY
                );
            }
        }
    }
}
