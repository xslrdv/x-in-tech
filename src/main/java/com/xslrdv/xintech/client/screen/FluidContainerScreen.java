package com.xslrdv.xintech.client.screen;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.FluidContainerMenu;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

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
            int color = getFluidRenderColor(fluid);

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
                List<Component> tooltip = new ArrayList<>();
                FluidStack fluid = this.menu.getFluid();
                int amount = this.menu.getFluidAmount();
                int capacity = this.menu.getFluidCapacity();

                if (!fluid.isEmpty() && amount > 0) {
                    ChatFormatting color = getFluidChatColor(fluid);
                    tooltip.add(fluid.getHoverName().copy().withStyle(color));
                    tooltip.add(
                        Component.literal(AmountFormatter.formatFluid(amount, capacity))
                            .withStyle(ChatFormatting.GRAY)
                    );
                } else {
                    tooltip.add(
                        Component.translatable("tooltip." + XInTech.MODID + ".fluid_title")
                            .withStyle(ChatFormatting.WHITE)
                    );
                    tooltip.add(
                        Component.translatable(
                            "tooltip." + XInTech.MODID + ".capacity",
                            AmountFormatter.formatFluid(capacity)
                        ).withStyle(ChatFormatting.GRAY)
                    );
                }

                graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
            }
        }
    }

    private static int getFluidRenderColor(FluidStack fluid) {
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

    private static ChatFormatting getFluidChatColor(FluidStack fluid) {
        if (fluid.is(Fluids.WATER)) {
            return ChatFormatting.AQUA;
        }
        if (fluid.is(Fluids.LAVA)) {
            return ChatFormatting.GOLD;
        }
        return ChatFormatting.WHITE;
    }
}
