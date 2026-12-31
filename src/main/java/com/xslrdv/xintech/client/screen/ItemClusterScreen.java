package com.xslrdv.xintech.client.screen;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.ItemClusterMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ItemClusterScreen extends AbstractContainerScreen<ItemClusterMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/gui/item_cluster.png");

    public ItemClusterScreen(ItemClusterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 156);
        this.titleLabelX = 8;
        this.titleLabelY = 7;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 68;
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

        String countText = this.menu.getStoredCount() + " / " + this.menu.getMaxCount();
        int textX = this.leftPos + (this.imageWidth - this.font.width(countText)) / 2;
        graphics.text(this.font, countText, textX, this.topPos + 60, 0xFFAAAAAA, true);

        super.extractContents(graphics);
    }
}
