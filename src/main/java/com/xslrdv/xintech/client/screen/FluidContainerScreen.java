package com.xslrdv.xintech.client.screen;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.client.tooltip.FluidContainerTooltip;
import com.xslrdv.xintech.menu.FluidContainerMenu;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidContainerScreen extends AbstractContainerScreen<FluidContainerMenu> {
    private static final Identifier TEXTURE =
        Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/gui/fluid_container.png");

    private static final int TANK_X = 71;
    private static final int TANK_Y = 19;
    private static final int TANK_WIDTH = 34;
    private static final int TANK_HEIGHT = 38;

    public FluidContainerScreen(FluidContainerMenu menu, Inventory playerInventory, Component title) {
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

        FluidStack fluid = this.menu.getFluid();
        int amount = this.menu.getFluidAmount();
        int capacity = this.menu.getFluidCapacity();

        if (!fluid.isEmpty() && amount > 0 && capacity > 0) {
            int filledHeight = Math.max(1, (int) ((long) amount * TANK_HEIGHT / capacity));
            int fillX = this.leftPos + TANK_X;
            int fillY = this.topPos + TANK_Y + (TANK_HEIGHT - filledHeight);
            int color = TooltipColors.forFluidRender(fluid);

            graphics.fill(
                fillX,
                fillY,
                fillX + TANK_WIDTH,
                fillY + filledHeight,
                color
            );
        }

        super.extractContents(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        if (this.menu.getCarried().isEmpty()) {
            int mouseX = graphics.mouseX();
            int mouseY = graphics.mouseY();

            if (this.isHovering(TANK_X, TANK_Y, TANK_WIDTH, TANK_HEIGHT, mouseX, mouseY)) {
                FluidContainerTooltip.renderFluidTankTooltip(
                    graphics,
                    this.font,
                    this.menu.getFluid(),
                    this.menu.getFluidAmount(),
                    this.menu.getFluidCapacity(),
                    mouseX,
                    mouseY
                );
            }
        }
    }
}
