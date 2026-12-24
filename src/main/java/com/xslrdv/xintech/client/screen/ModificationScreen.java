package com.xslrdv.xintech.client.screen;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.client.tooltip.ModificationTooltip;
import com.xslrdv.xintech.item.ModuleItem;
import com.xslrdv.xintech.menu.ModificationMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModificationScreen extends AbstractContainerScreen<ModificationMenu> {
    private static final Identifier BACKGROUND_LOCATION =
        Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/gui/modification.png");

    private static final int TEX_WIDTH = 256;
    private static final int TEX_HEIGHT = 256;

    // Energy bar
    private static final int ENERGY_BAR_X = 163;
    private static final int ENERGY_BAR_Y = 18;
    private static final int ENERGY_BAR_U = 177;
    private static final int ENERGY_BAR_V = 1;
    private static final int ENERGY_BAR_WIDTH = 4;
    private static final int ENERGY_BAR_HEIGHT = 30;

    // Progress arrow
    private static final int ARROW_X = 14;
    private static final int ARROW_Y = 27;
    private static final int ARROW_U = 182;
    private static final int ARROW_V = 17;
    private static final int ARROW_WIDTH = 11;
    private static final int ARROW_HEIGHT = 22;

    // Modification list area
    private static final int LIST_X = 30;
    private static final int LIST_Y = 18;
    private static final int LIST_TOTAL_WIDTH = 115;
    private static final int SCROLL_WIDTH = 6;
    private static final int LIST_WIDTH = LIST_TOTAL_WIDTH - SCROLL_WIDTH;
    private static final int LIST_HEIGHT = 52;

    private static final int ROW_HEIGHT = 13;
    private static final int ROW_PADDING_X = 1;
    private static final float ICON_SCALE = 0.625F;
    private static final int ICON_DISPLAY_SIZE = 10;
    private static final float TEXT_SCALE = 0.75F;

    // Scrollbar
    private static final int SCROLL_X = LIST_X + LIST_WIDTH;
    private static final int SCROLL_Y = LIST_Y;
    private static final int SCROLL_HEIGHT = LIST_HEIGHT;

    private static final int THUMB_U = 182;
    private static final int THUMB_V = 1;
    private static final int THUMB_DISABLED_U = 189;
    private static final int THUMB_DISABLED_V = 1;
    private static final int THUMB_WIDTH = 6;
    private static final int THUMB_HEIGHT = 16;

    private float scrollOffs = 0.0F;
    private boolean scrolling = false;
    private float dragOffsetY = 0.0F;

    public record ModEntry(ItemStack icon, Component name, int count, int maxCount) {}

    public ModificationScreen(ModificationMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.titleLabelX = 7;
        this.titleLabelY = 7;
        this.inventoryLabelX = 7;
        this.inventoryLabelY = 74;
    }

    private List<ModEntry> getInstalledModifications() {
        ItemStack target = this.menu.getTargetItem();
        if (target.isEmpty()) {
            return Collections.emptyList();
        }

        List<ItemStack> modules = ModuleItem.getModules(target);
        List<ModEntry> result = new ArrayList<>(modules.size());
        for (ItemStack stack : modules) {
            int maxCount = ModuleItem.getMaxCount(stack);
            Component shortName = Component.translatable(stack.getItem().getDescriptionId() + ".short");
            result.add(new ModEntry(stack, shortName, stack.getCount(), maxCount));
        }
        return result;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics) {
        clampScroll();

        graphics.blit(
            GuiPipeline.TEXTURED,
            BACKGROUND_LOCATION,
            this.leftPos, this.topPos,
            0, 0,
            this.imageWidth, this.imageHeight,
            TEX_WIDTH, TEX_HEIGHT
        );

        int filledHeight = this.menu.getEnergyScaled(ENERGY_BAR_HEIGHT);
        if (filledHeight > 0) {
            int offset = ENERGY_BAR_HEIGHT - filledHeight;
            graphics.blit(
                GuiPipeline.TEXTURED,
                BACKGROUND_LOCATION,
                this.leftPos + ENERGY_BAR_X,
                this.topPos + ENERGY_BAR_Y + offset,
                ENERGY_BAR_U,
                ENERGY_BAR_V + offset,
                ENERGY_BAR_WIDTH,
                filledHeight,
                TEX_WIDTH, TEX_HEIGHT
            );
        }

        // Progress arrow (fills bottom to top)
        if (this.menu.isInstalling()) {
            int progressHeight = this.menu.getInstallProgressScaled(ARROW_HEIGHT);
            if (progressHeight > 0) {
                int offset = ARROW_HEIGHT - progressHeight;
                graphics.blit(
                    GuiPipeline.TEXTURED,
                    BACKGROUND_LOCATION,
                    this.leftPos + ARROW_X,
                    this.topPos + ARROW_Y + offset,
                    ARROW_U,
                    ARROW_V + offset,
                    ARROW_WIDTH,
                    progressHeight,
                    TEX_WIDTH, TEX_HEIGHT
                );
            }
        }

        extractModificationList(graphics);

        super.extractContents(graphics);
    }

    private void extractModificationList(GuiGraphicsExtractor graphics) {
        List<ModEntry> entries = getInstalledModifications();
        int listAbsX = this.leftPos + LIST_X;
        int listAbsY = this.topPos + LIST_Y;

        int maxScroll = getMaxScrollPixels(entries.size());
        int scrollPx = Math.round(this.scrollOffs * maxScroll);

        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        graphics.enableScissor(
            listAbsX,
            listAbsY,
            listAbsX + LIST_WIDTH,
            listAbsY + LIST_HEIGHT
        );

        for (int i = 0; i < entries.size(); i++) {
            ModEntry entry = entries.get(i);
            int rowY = listAbsY + i * ROW_HEIGHT - scrollPx;

            if (rowY + ROW_HEIGHT < listAbsY || rowY > listAbsY + LIST_HEIGHT) {
                continue;
            }

            boolean hovered = mouseX >= listAbsX && mouseX < listAbsX + LIST_WIDTH
                && mouseY >= Math.max(rowY, listAbsY) && mouseY < Math.min(rowY + ROW_HEIGHT, listAbsY + LIST_HEIGHT);

            if (hovered) {
                graphics.requestCursor(CursorTypes.POINTING_HAND);
                graphics.fill(
                    listAbsX, rowY,
                    listAbsX + LIST_WIDTH, rowY + ROW_HEIGHT,
                    0x26FFFFFF
                );
            }

            boolean enabled = ModuleItem.isModuleEnabled(this.menu.getTargetItem(), entry.icon().getItem());

            // Icon
            int iconX = listAbsX + ROW_PADDING_X;
            int iconY = rowY + (ROW_HEIGHT - ICON_DISPLAY_SIZE) / 2;
            graphics.pose().pushMatrix();
            graphics.pose().translate(iconX, iconY);
            graphics.pose().scale(ICON_SCALE, ICON_SCALE);
            graphics.item(entry.icon(), 0, 0);
            graphics.pose().popMatrix();

            // Module Count: GOLD when enabled, DARK_RED when disabled
            String countText = entry.count() + "/" + entry.maxCount();
            int countWidthScaled = Math.round(this.font.width(countText) * TEXT_SCALE);
            int countX = listAbsX + LIST_WIDTH - ROW_PADDING_X - countWidthScaled;
            float textY = rowY + (ROW_HEIGHT - this.font.lineHeight * TEXT_SCALE) / 2.0F;

            graphics.pose().pushMatrix();
            graphics.pose().translate(countX, textY);
            graphics.pose().scale(TEXT_SCALE, TEXT_SCALE);
            graphics.text(
                this.font,
                Component.literal(countText).withStyle(enabled ? ChatFormatting.GOLD : ChatFormatting.DARK_RED),
                0,
                0,
                enabled ? 0xFFFFAA00 : 0xFFAA0000,
                true
            );
            graphics.pose().popMatrix();

            // Name between icon and count: WHITE when enabled, DARK_RED when disabled
            int nameX = iconX + ICON_DISPLAY_SIZE + 2;
            int maxNameWidthScaled = countX - nameX - 2;
            if (maxNameWidthScaled > 0) {
                int maxUnscaledWidth = Math.round(maxNameWidthScaled / TEXT_SCALE);
                String trimmedName = this.font.plainSubstrByWidth(entry.name().getString(), maxUnscaledWidth);

                graphics.pose().pushMatrix();
                graphics.pose().translate(nameX, textY);
                graphics.pose().scale(TEXT_SCALE, TEXT_SCALE);
                graphics.text(
                    this.font,
                    trimmedName,
                    0,
                    0,
                    enabled ? 0xFFFFFFFF : 0xFFAA0000,
                    true
                );
                graphics.pose().popMatrix();
            }
        }

        graphics.disableScissor();

        extractScrollbar(graphics, entries.size());
    }

    //#region ScrollBar logic
    private void extractScrollbar(GuiGraphicsExtractor graphics, int entryCount) {
        boolean canScroll = getMaxScrollPixels(entryCount) > 0;
        int thumbOffset = canScroll ? (int) ((SCROLL_HEIGHT - THUMB_HEIGHT) * this.scrollOffs) : 0;
        int thumbU = canScroll ? THUMB_U : THUMB_DISABLED_U;
        int thumbV = canScroll ? THUMB_V : THUMB_DISABLED_V;

        graphics.blit(
            GuiPipeline.TEXTURED,
            BACKGROUND_LOCATION,
            this.leftPos + SCROLL_X,
            this.topPos + SCROLL_Y + thumbOffset,
            thumbU,
            thumbV,
            THUMB_WIDTH,
            THUMB_HEIGHT,
            TEX_WIDTH, TEX_HEIGHT
        );
    }

    private int getMaxScrollPixels(int entryCount) {
        return Math.max(0, entryCount * ROW_HEIGHT - LIST_HEIGHT);
    }

    private boolean isScrollBarActive() {
        return getMaxScrollPixels(getInstalledModifications().size()) > 0;
    }

    private void updateScrollFromMouse(double mouseY) {
        int top = this.topPos + SCROLL_Y;
        float scrollableTrack = (float) (SCROLL_HEIGHT - THUMB_HEIGHT);
        this.scrollOffs = ((float) mouseY - (float) top - this.dragOffsetY) / scrollableTrack;
        this.scrollOffs = Math.clamp(this.scrollOffs, 0.0F, 1.0F);
    }

    private void clampScroll() {
        if (!isScrollBarActive()) {
            this.scrollOffs = 0.0F;
            this.scrolling = false;
        } else {
            this.scrollOffs = Math.clamp(this.scrollOffs, 0.0F, 1.0F);
        }
    }
    //#endregion

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        this.scrolling = false;

        if ((event.button() == 0 || event.button() == 1) && isScrollBarActive()) {
            int scrollAbsX = this.leftPos + SCROLL_X;
            int scrollAbsY = this.topPos + SCROLL_Y;
            if (event.x() >= scrollAbsX && event.x() < scrollAbsX + SCROLL_WIDTH
                    && event.y() >= scrollAbsY && event.y() < scrollAbsY + SCROLL_HEIGHT) {
                int thumbTop = scrollAbsY + (int) ((SCROLL_HEIGHT - THUMB_HEIGHT) * this.scrollOffs);
                if (event.y() >= thumbTop && event.y() <= thumbTop + THUMB_HEIGHT) {
                    this.dragOffsetY = (float) (event.y() - thumbTop);
                } else {
                    this.dragOffsetY = THUMB_HEIGHT / 2.0F;
                }
                this.scrolling = true;
                this.setDragging(true);
                updateScrollFromMouse(event.y());
                return true;
            }
        }

        // Click on modification row:
        // Shift + click = toggle module on/off
        // Ctrl + click  = remove 1 module to player inventory
        if ((event.button() == 0 || event.button() == 1) && (event.hasShiftDown() || event.hasControlDown())) {
            List<ModEntry> entries = getInstalledModifications();
            int listAbsX = this.leftPos + LIST_X;
            int listAbsY = this.topPos + LIST_Y;
            int maxScroll = getMaxScrollPixels(entries.size());
            int scrollPx = Math.round(this.scrollOffs * maxScroll);

            if (event.x() >= listAbsX && event.x() < listAbsX + LIST_WIDTH
                    && event.y() >= listAbsY && event.y() < listAbsY + LIST_HEIGHT) {
                for (int i = 0; i < entries.size(); i++) {
                    int rowY = listAbsY + i * ROW_HEIGHT - scrollPx;
                    if (event.y() >= rowY && event.y() < rowY + ROW_HEIGHT) {
                        if (this.minecraft != null && this.minecraft.gameMode != null) {
                            int buttonId = event.hasShiftDown()
                                ? ModificationMenu.TOGGLE_MODULE_BUTTON_OFFSET + i
                                : i;
                            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
                        }
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.scrolling && isScrollBarActive() && (event.button() == 0 || event.button() == 1)) {
            updateScrollFromMouse(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if ((event.button() == 0 || event.button() == 1) && this.scrolling) {
            this.scrolling = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isScrollBarActive()) {
            boolean inList = mouseX >= this.leftPos + LIST_X && mouseX < this.leftPos + LIST_X + LIST_TOTAL_WIDTH
                && mouseY >= this.topPos + LIST_Y && mouseY < this.topPos + LIST_Y + LIST_HEIGHT;
            if (inList) {
                int maxScroll = getMaxScrollPixels(getInstalledModifications().size());
                float step = (float) (scrollY * ROW_HEIGHT) / (float) maxScroll;
                this.scrollOffs = Math.clamp(this.scrollOffs - step, 0.0F, 1.0F);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        if (this.menu.getCarried().isEmpty()) {
            int mouseX = graphics.mouseX();
            int mouseY = graphics.mouseY();

            if (this.isHovering(ENERGY_BAR_X, ENERGY_BAR_Y, ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT, mouseX, mouseY)) {
                ModificationTooltip.renderEnergyBarTooltip(
                    graphics, this.font, this.menu.getEnergy(), this.menu.getMaxEnergy(), mouseX, mouseY
                );
            } else {
                // Tooltip for hover on module row
                List<ModEntry> entries = getInstalledModifications();
                int listAbsX = this.leftPos + LIST_X;
                int listAbsY = this.topPos + LIST_Y;
                int maxScroll = getMaxScrollPixels(entries.size());
                int scrollPx = Math.round(this.scrollOffs * maxScroll);

                if (mouseX >= listAbsX && mouseX < listAbsX + LIST_WIDTH
                        && mouseY >= listAbsY && mouseY < listAbsY + LIST_HEIGHT) {
                    for (int i = 0; i < entries.size(); i++) {
                        int rowY = listAbsY + i * ROW_HEIGHT - scrollPx;
                        if (mouseY >= rowY && mouseY < rowY + ROW_HEIGHT) {
                            ModEntry entry = entries.get(i);
                            ModificationTooltip.renderModuleRowTooltip(
                                graphics, this.font, this.menu.getTargetItem(), entry.icon(),
                                entry.count(), entry.maxCount(), mouseX, mouseY
                            );
                            break;
                        }
                    }
                }
            }
        }
    }
}
