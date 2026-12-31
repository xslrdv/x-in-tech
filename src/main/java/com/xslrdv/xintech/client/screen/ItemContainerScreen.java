package com.xslrdv.xintech.client.screen;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.ItemContainerMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ItemContainerScreen extends AbstractContainerScreen<ItemContainerMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/gui/item_container.png");

    public ItemContainerScreen(ItemContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 194, 240);
        this.titleLabelX = 8;
        this.titleLabelY = 7;
        this.inventoryLabelX = 17;
        this.inventoryLabelY = 147;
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

        super.extractContents(graphics);
    }
}
