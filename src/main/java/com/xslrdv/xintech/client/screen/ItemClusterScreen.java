package com.xslrdv.xintech.client.screen;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.ItemClusterMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ItemClusterScreen extends AbstractContainerScreen<ItemClusterMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/gui/item_cluster.png");

    private Button takeStackButton;
    private Button takeOneButton;

    private int cachedMaxStackSize = 64;

    public ItemClusterScreen(ItemClusterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 156);
        this.titleLabelX = 8;
        this.titleLabelY = 7;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 63;
    }

    @Override
    protected void init() {
        super.init();

        int leftBtnX = this.leftPos + 53;
        int rightBtnX = this.leftPos + 105;
        int btnY = this.topPos + 30;

        this.takeStackButton = this.addRenderableWidget(
            Button.builder(
                Component.literal(String.valueOf(this.menu.getItemMaxStackSize())),
                btn -> {
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        this.minecraft.gameMode.handleInventoryButtonClick(
                            this.menu.containerId,
                            ItemClusterMenu.BUTTON_TAKE_STACK
                        );
                    }
                }
            )
            .bounds(leftBtnX, btnY, 18, 16)
            .build()
        );

        this.takeOneButton = this.addRenderableWidget(
            Button.builder(
                Component.literal("1"),
                btn -> {
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        this.minecraft.gameMode.handleInventoryButtonClick(
                            this.menu.containerId,
                            ItemClusterMenu.BUTTON_TAKE_ONE
                        );
                    }
                }
            )
            .bounds(rightBtnX, btnY, 16, 16)
            .build()
        );
    }


    @Override
    public void extractContents(GuiGraphicsExtractor graphics) {
        int stored = this.menu.getStoredCount();
        boolean hasItems = stored > 0;

        if (hasItems && !this.menu.getSlot(ItemClusterMenu.CLUSTER_SLOT).getItem().isEmpty()) {
            this.cachedMaxStackSize = this.menu.getItemMaxStackSize();
        } else if (!hasItems) {
            this.cachedMaxStackSize = 64;
        }

        if (this.takeStackButton != null) {
            this.takeStackButton.active = hasItems;
            this.takeStackButton.setMessage(
                Component.literal(String.valueOf(this.cachedMaxStackSize))
            );
        }
        if (this.takeOneButton != null) {
            this.takeOneButton.active = hasItems;
        }

        graphics.blit(
            GuiPipeline.TEXTURED,
            TEXTURE,
            this.leftPos, this.topPos,
            0, 0,
            this.imageWidth, this.imageHeight,
            256, 256
        );

        String storedText = String.valueOf(stored);
        String maxText = " / " + this.menu.getMaxCount();
        int totalWidth = this.font.width(storedText) + this.font.width(maxText);
        int textX = this.leftPos + (this.imageWidth - totalWidth) / 2;
        int textY = this.topPos + 53;

        graphics.text(this.font, storedText, textX, textY, 0xFFFFFFFF, true);
        graphics.text(this.font, maxText, textX + this.font.width(storedText), textY, 0xFF737373, false);

        super.extractContents(graphics);
    }
}
