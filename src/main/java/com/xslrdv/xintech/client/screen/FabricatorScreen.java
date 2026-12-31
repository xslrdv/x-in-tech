package com.xslrdv.xintech.client.screen;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.client.ClientRecipeCacheEvents;
import com.xslrdv.xintech.client.tooltip.FabricatorTooltip;
import com.xslrdv.xintech.item.EnergyShieldItem;
import com.xslrdv.xintech.menu.FabricatorMenu;
import com.xslrdv.xintech.network.FillFabricatorRecipePayload;
import com.xslrdv.xintech.recipe.FabricatorRecipe;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FabricatorScreen extends AbstractContainerScreen<FabricatorMenu> {
    private static final Identifier BACKGROUND_LOCATION =
        Identifier.fromNamespaceAndPath(XInTech.MODID, "textures/gui/fabricator.png");

    private static final int TEX_WIDTH = 512;
    private static final int TEX_HEIGHT = 256;

    // Input grid and output coordinates
    private static final int INPUT_GRID_X = FabricatorMenu.INPUT_GRID_X;
    private static final int INPUT_GRID_Y = FabricatorMenu.INPUT_GRID_Y;
    private static final int OUTPUT_SLOT_X = FabricatorMenu.OUTPUT_SLOT_X;
    private static final int OUTPUT_SLOT_Y = FabricatorMenu.OUTPUT_SLOT_Y;

    // Energy bar
    private static final int ENERGY_BAR_X = 281;
    private static final int ENERGY_BAR_Y = 22;
    private static final int ENERGY_BAR_U = 294;
    private static final int ENERGY_BAR_V = 1;
    private static final int ENERGY_BAR_WIDTH = 4;
    private static final int ENERGY_BAR_HEIGHT = 30;

    // Craft button (below progress bar)
    private static final int CRAFT_BUTTON_X = 182;
    private static final int CRAFT_BUTTON_Y = 56;
    private static final int CRAFT_BUTTON_WIDTH = 34;
    private static final int CRAFT_BUTTON_HEIGHT = 16;
    private static final int CHECKBOX_X = 220;
    private static final int CHECKBOX_Y = 56;
    private static final int CHECKBOX_SIZE = 16;
    private static final int CHECKBOX_HOVER_U = 294;
    private static final int CHECKBOX_HOVER_V = 84;
    private static final int CHECKBOX_CHECKED_U = 294;
    private static final int CHECKBOX_CHECKED_V = 101;

    // Progress bar
    private static final int PROCESS_BAR_X = 182;
    private static final int PROCESS_BAR_Y = 45;
    private static final int PROCESS_BAR_U = 299;
    private static final int PROCESS_BAR_V = 1;
    private static final int PROCESS_BAR_WIDTH = 24;
    private static final int PROCESS_BAR_HEIGHT = 7;

    // Search box (above recipe list)
    private static final int SEARCH_X = 7;
    private static final int SEARCH_Y = 7;
    private static final int SEARCH_WIDTH = 113;
    private static final int SEARCH_HEIGHT = 14;

    // Recipe list area
    private static final int LIST_X = 8;
    private static final int LIST_Y = 22;
    private static final int LIST_WIDTH = 105;
    private static final int LIST_HEIGHT = 157;

    private static final int RECIPE_BTN_SIZE = 25;
    private static final int RECIPE_GAP = 1;
    private static final int RECIPE_STEP = RECIPE_BTN_SIZE + RECIPE_GAP;
    private static final int RECIPE_COLS = 4;
    private static final int RECIPE_ROWS = 6;
    private static final int BOOK_PER_PAGE = RECIPE_COLS * RECIPE_ROWS;

    private static final int RECIPE_BTN_WHITE_U = 294;
    private static final int RECIPE_BTN_WHITE_V = 32;
    private static final int RECIPE_BTN_RED_U = 294;
    private static final int RECIPE_BTN_RED_V = 58;

    private static final int RECIPE_ICON_OFFSET = 2 + (20 - 16) / 2;

    private static final int RECIPE_INNER_OFFSET = 2;
    private static final int RECIPE_INNER_SIZE = 20;

    // Scrollbar
    private static final int SCROLL_X = 113;
    private static final int SCROLL_Y = LIST_Y;
    private static final int SCROLL_WIDTH = 6;
    private static final int SCROLL_HEIGHT = LIST_HEIGHT;

    private static final int THUMB_U = 299;
    private static final int THUMB_V = 9;
    private static final int THUMB_DISABLED_U = 306;
    private static final int THUMB_DISABLED_V = 9;
    private static final int THUMB_WIDTH = 6;
    private static final int THUMB_HEIGHT = 15;

    // Upgrade toggle button (top-right, overlaps main texture by 3px)
    private static final int UPGRADE_BTN_X = 290;
    private static final int UPGRADE_BTN_Y = 0;
    private static final int UPGRADE_BTN_U = 324;
    private static final int UPGRADE_BTN_V = 1;
    private static final int UPGRADE_BTN_WIDTH = 28;
    private static final int UPGRADE_BTN_HEIGHT = 24;

    // Upgrade panel (below button, shifted 3px up -> 24 - 3 = 21)
    private static final int UPGRADE_PANEL_X = 290;
    private static final int UPGRADE_PANEL_Y = 21;
    private static final int UPGRADE_PANEL_U = 320;
    private static final int UPGRADE_PANEL_V = 26;
    private static final int UPGRADE_PANEL_WIDTH = 28;
    private static final int UPGRADE_PANEL_HEIGHT = 59;

    private Button craftButton;
    private EditBox searchBox;
    private String searchQuery = "";
    private boolean waitingForCraftStart = false;
    private int waitTicks = 0;

    private float scrollOffs = 0.0F;
    private boolean scrolling = false;
    private int startIndex = 0;
    private float dragOffsetY = 0.0F;

    private ClientRecipeCacheEvents.RecipeEntry ghostRecipe = null;
    private boolean ghostOutputOnly = false;
    private int ghostClickLockTicks = 0;
    private int ghostCycleTicks = 0;

    public FabricatorScreen(FabricatorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 293, 187);
        this.titleLabelX = 125;
        this.titleLabelY = 7;
        this.inventoryLabelX = 125;
        this.inventoryLabelY = 94;
    }

    @Override
    protected void init() {
        super.init();

        this.craftButton = this.addRenderableWidget(
            Button.builder(
                Component.literal("»"),
                button -> {
                    if (this.menu.isCrafting() || this.waitingForCraftStart) {
                        return;
                    }
                    this.waitingForCraftStart = true;
                    this.waitTicks = 0;
                    button.active = false;
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        boolean loop = this.minecraft.hasShiftDown();
                        this.minecraft.gameMode.handleInventoryButtonClick(
                            this.menu.containerId,
                            loop ? FabricatorMenu.CRAFT_LOOP_BUTTON_ID : FabricatorMenu.CRAFT_BUTTON_ID
                        );
                    }
                }
            )
            .bounds(
                this.leftPos + CRAFT_BUTTON_X,
                this.topPos + CRAFT_BUTTON_Y,
                CRAFT_BUTTON_WIDTH,
                CRAFT_BUTTON_HEIGHT
            )
            .build()
        );

        this.craftButton.active = this.menu.canCraft();

        this.searchBox = new EditBox(
            this.font,
            this.leftPos + SEARCH_X,
            this.topPos + SEARCH_Y,
            SEARCH_WIDTH,
            SEARCH_HEIGHT,
            Component.translatable("itemGroup.search")
        );
        this.searchBox.setMaxLength(50);
        this.searchBox.setBordered(true);
        this.searchBox.setVisible(true);
        this.searchBox.setTextColor(0xFFFFFFFF);
        this.searchBox.setHint(
            Component.translatable("gui.recipebook.search_hint")
                .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY)
        );
        this.searchBox.setResponder(text -> {
            String normalized = text.toLowerCase(Locale.ROOT).trim();
            if (!normalized.equals(this.searchQuery)) {
                this.searchQuery = normalized;
                this.scrollOffs = 0.0F;
                this.startIndex = 0;
                this.scrolling = false;
            }
        });
        this.addRenderableWidget(this.searchBox);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            if (event.isEscape()) {
                this.searchBox.setFocused(false);
                return true;
            }
            if (this.searchBox.keyPressed(event)) {
                return true;
            }
            if (this.minecraft != null && this.minecraft.options.keyInventory.matches(event)) {
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    protected boolean hasClickedOutside(double mx, double my) {
        boolean inUpgradeBtn = mx >= this.leftPos + UPGRADE_BTN_X
            && mx < this.leftPos + UPGRADE_BTN_X + UPGRADE_BTN_WIDTH
            && my >= this.topPos + UPGRADE_BTN_Y
            && my < this.topPos + UPGRADE_BTN_Y + UPGRADE_BTN_HEIGHT;

        boolean inUpgradePanel = this.menu.isUpgradesOpen()
            && mx >= this.leftPos + UPGRADE_PANEL_X
            && mx < this.leftPos + UPGRADE_PANEL_X + UPGRADE_PANEL_WIDTH
            && my >= this.topPos + UPGRADE_PANEL_Y
            && my < this.topPos + UPGRADE_PANEL_Y + UPGRADE_PANEL_HEIGHT;

        if (inUpgradeBtn || inUpgradePanel) {
            return false;
        }
        return super.hasClickedOutside(mx, my);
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

        if (this.menu.isCrafting() && !this.waitingForCraftStart) {
            int processWidth = this.menu.getProcessScaled(PROCESS_BAR_WIDTH);
            if (processWidth > 0) {
                graphics.blit(
                    GuiPipeline.TEXTURED,
                    BACKGROUND_LOCATION,
                    this.leftPos + PROCESS_BAR_X,
                    this.topPos + PROCESS_BAR_Y,
                    PROCESS_BAR_U,
                    PROCESS_BAR_V,
                    processWidth,
                    PROCESS_BAR_HEIGHT,
                    TEX_WIDTH, TEX_HEIGHT
                );
            }
        }

        extractRecipeList(graphics);
        extractGhostRecipe(graphics);
        extractRecipeInfo(graphics);

        // Upgrade toggle button
        int btnX = this.leftPos + UPGRADE_BTN_X;
        int btnY = this.topPos + UPGRADE_BTN_Y;

        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        if (mouseX >= btnX && mouseX < btnX + UPGRADE_BTN_WIDTH
                && mouseY >= btnY && mouseY < btnY + UPGRADE_BTN_HEIGHT) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
        }

        graphics.blit(
            GuiPipeline.TEXTURED,
            BACKGROUND_LOCATION,
            btnX,
            btnY,
            UPGRADE_BTN_U,
            UPGRADE_BTN_V,
            UPGRADE_BTN_WIDTH,
            UPGRADE_BTN_HEIGHT,
            TEX_WIDTH, TEX_HEIGHT
        );

        // Upgrade panel (if open)
        if (this.menu.isUpgradesOpen()) {
            graphics.blit(
                GuiPipeline.TEXTURED,
                BACKGROUND_LOCATION,
                this.leftPos + UPGRADE_PANEL_X,
                this.topPos + UPGRADE_PANEL_Y,
                UPGRADE_PANEL_U,
                UPGRADE_PANEL_V,
                UPGRADE_PANEL_WIDTH,
                UPGRADE_PANEL_HEIGHT,
                TEX_WIDTH, TEX_HEIGHT
            );
        }

        // Auto-craft checkbox
        int cbX = this.leftPos + CHECKBOX_X;
        int cbY = this.topPos + CHECKBOX_Y;
        boolean cbHovered = mouseX >= cbX && mouseX < cbX + CHECKBOX_SIZE
                && mouseY >= cbY && mouseY < cbY + CHECKBOX_SIZE;

        if (cbHovered) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
        }

        if (this.menu.isAutoCraft()) {
            graphics.blit(
                GuiPipeline.TEXTURED,
                BACKGROUND_LOCATION,
                cbX,
                cbY,
                CHECKBOX_CHECKED_U,
                CHECKBOX_CHECKED_V,
                CHECKBOX_SIZE,
                CHECKBOX_SIZE,
                TEX_WIDTH, TEX_HEIGHT
            );
        } else if (cbHovered) {
            graphics.blit(
                GuiPipeline.TEXTURED,
                BACKGROUND_LOCATION,
                cbX,
                cbY,
                CHECKBOX_HOVER_U,
                CHECKBOX_HOVER_V,
                CHECKBOX_SIZE,
                CHECKBOX_SIZE,
                TEX_WIDTH, TEX_HEIGHT
            );
        }

        super.extractContents(graphics);
    }

    private void extractRecipeList(GuiGraphicsExtractor graphics) {
        int listAbsX = this.leftPos + LIST_X;
        int listAbsY = this.topPos + LIST_Y;

        List<ClientRecipeCacheEvents.RecipeEntry> recipes = getSortedRecipes();
        int startIdx = this.startIndex * RECIPE_COLS;
        int visibleCount = Math.min(recipes.size() - startIdx, BOOK_PER_PAGE);

        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        graphics.enableScissor(
            listAbsX,
            listAbsY,
            listAbsX + LIST_WIDTH,
            listAbsY + LIST_HEIGHT
        );

        for (int i = 0; i < visibleCount; i++) {
            ClientRecipeCacheEvents.RecipeEntry entry = recipes.get(startIdx + i);
            int col = i % RECIPE_COLS;
            int row = i / RECIPE_COLS;

            int btnX = listAbsX + RECIPE_GAP + col * RECIPE_STEP;
            int btnY = listAbsY + RECIPE_GAP + row * RECIPE_STEP;

            boolean canCraft = canCraftRecipe(entry);
            int texU = canCraft ? RECIPE_BTN_WHITE_U : RECIPE_BTN_RED_U;
            int texV = canCraft ? RECIPE_BTN_WHITE_V : RECIPE_BTN_RED_V;

            // Background button recipe item
            graphics.blit(
                GuiPipeline.TEXTURED,
                BACKGROUND_LOCATION,
                btnX, btnY,
                texU, texV,
                RECIPE_BTN_SIZE, RECIPE_BTN_SIZE,
                TEX_WIDTH, TEX_HEIGHT
            );

            int innerX = btnX + RECIPE_INNER_OFFSET;
            int innerY = btnY + RECIPE_INNER_OFFSET;

            // Light glow on hover
            boolean hovered = mouseX >= btnX && mouseX < btnX + RECIPE_BTN_SIZE
                && mouseY >= btnY && mouseY < btnY + RECIPE_BTN_SIZE;
            if (hovered) {
                graphics.requestCursor(CursorTypes.POINTING_HAND);
                graphics.fill(
                    innerX, innerY,
                    innerX + RECIPE_INNER_SIZE, innerY + RECIPE_INNER_SIZE,
                    0x33FFFFFF
                );
            }

            // Item icon
            graphics.item(entry.output(), btnX + RECIPE_ICON_OFFSET, btnY + RECIPE_ICON_OFFSET);
        }

        graphics.disableScissor();

        extractScrollbar(graphics);
    }

    private void extractRecipeInfo(GuiGraphicsExtractor graphics) {
        ClientRecipeCacheEvents.RecipeEntry infoRecipe = this.ghostRecipe != null
            ? this.ghostRecipe
            : findMatchingRecipeFromGrid();

        if (infoRecipe == null) {
            return;
        }

        // Draw FE and Time up on progress bar
        String feText = AmountFormatter.formatEnergy(infoRecipe.energyCost());
        float seconds;
        String timeText;

        if (this.menu.isCrafting() && !this.waitingForCraftStart) {
            int remainingTicks = Math.max(0, this.menu.getMaxProcess() - this.menu.getProcessProgress());
            seconds = remainingTicks / 20.0f;
            timeText = String.format(Locale.ROOT, "%.1f sec", seconds);
        } else {
            int modifiedTicks = this.menu.getModifiedCraftingTime(infoRecipe.craftingTime());
            seconds = modifiedTicks / 20.0f;
            timeText = (seconds == (int) seconds)
                ? ((int) seconds) + " sec"
                : String.format(Locale.ROOT, "%.1f sec", seconds);
        }

        float metaScale = 0.7f;
        float centerX = this.leftPos + PROCESS_BAR_X + PROCESS_BAR_WIDTH / 2.0f;
        int feWidthScaled = Math.round(this.font.width(feText) * metaScale);
        int timeWidthScaled = Math.round(this.font.width(timeText) * metaScale);

        // Check enough of energy for craft
        boolean hasEnoughEnergy = this.menu.isCrafting() || this.menu.getEnergy() >= infoRecipe.energyCost();
        int feColor = hasEnoughEnergy ? 0xFF737373 : 0xFFc00000;

        // Row with FE
        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX - feWidthScaled / 2.0f, this.topPos + PROCESS_BAR_Y - 18.0f);
        graphics.pose().scale(metaScale, metaScale);
        graphics.text(this.font, feText, 0, 0, feColor, false);
        graphics.pose().popMatrix();

        // Row with Time
        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX - timeWidthScaled / 2.0f, this.topPos + PROCESS_BAR_Y - 9.0f);
        graphics.pose().scale(metaScale, metaScale);
        graphics.text(this.font, timeText, 0, 0, 0xFF737373, false);
        graphics.pose().popMatrix();
    }

    //#region ScrollBar logic
    private void extractScrollbar(GuiGraphicsExtractor graphics) {
        boolean canScroll = isScrollBarActive();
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

    private void updateScrollFromMouse(double mouseY) {
        int top = this.topPos + SCROLL_Y;
        float scrollableTrack = (float) (SCROLL_HEIGHT - THUMB_HEIGHT);

        this.scrollOffs = ((float) mouseY - (float) top - this.dragOffsetY) / scrollableTrack;
        this.scrollOffs = Math.clamp(this.scrollOffs, 0.0F, 1.0F);
        this.startIndex = (int) ((double) (this.scrollOffs * (float) getOffscreenRows()) + 0.5D);
    }

    private int getTotalRows() {
        int count = getSortedRecipes().size();
        return (count + RECIPE_COLS - 1) / RECIPE_COLS;
    }

    private boolean isScrollBarActive() {
        return getTotalRows() > RECIPE_ROWS;
    }

    private int getOffscreenRows() {
        return Math.max(0, getTotalRows() - RECIPE_ROWS);
    }

    private void clampScroll() {
        if (!isScrollBarActive()) {
            this.scrollOffs = 0.0F;
            this.startIndex = 0;
            this.scrolling = false;
        } else {
            this.scrollOffs = Math.clamp(this.scrollOffs, 0.0F, 1.0F);
            this.startIndex = Math.max(0, (int) ((double) (this.scrollOffs * (float) getOffscreenRows()) + 0.5D));
        }
    }
    //#endregion

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        if (this.menu.getCarried().isEmpty()) {
            int mouseX = graphics.mouseX();
            int mouseY = graphics.mouseY();

            if (this.isHovering(ENERGY_BAR_X, ENERGY_BAR_Y, ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT, mouseX, mouseY)) {
                FabricatorTooltip.renderEnergyBarTooltip(
                    graphics,
                    this.font,
                    this.menu.getEnergy(),
                    this.menu.getMaxEnergy(),
                    mouseX,
                    mouseY
                );
            } else {
                // Tooltip for recipe button in grid
                int listAbsX = this.leftPos + LIST_X;
                int listAbsY = this.topPos + LIST_Y;
                List<ClientRecipeCacheEvents.RecipeEntry> recipes = getSortedRecipes();
                int startIdx = this.startIndex * RECIPE_COLS;
                int visibleCount = Math.min(recipes.size() - startIdx, BOOK_PER_PAGE);

                for (int i = 0; i < visibleCount; i++) {
                    int col = i % RECIPE_COLS;
                    int row = i / RECIPE_COLS;
                    int btnX = listAbsX + RECIPE_GAP + col * RECIPE_STEP;
                    int btnY = listAbsY + RECIPE_GAP + row * RECIPE_STEP;

                    if (mouseX >= btnX && mouseX < btnX + RECIPE_BTN_SIZE
                            && mouseY >= btnY && mouseY < btnY + RECIPE_BTN_SIZE) {
                        ClientRecipeCacheEvents.RecipeEntry entry = recipes.get(startIdx + i);
                        FabricatorTooltip.renderItemStackTooltip(graphics, this.font, entry.output(), mouseX, mouseY);
                        break;
                    }
                }
            }

            if (this.ghostRecipe != null) {
                boolean shown = false;

                if (!this.ghostOutputOnly && !this.menu.isCrafting()) {
                    List<List<ItemStack>> inputs = this.ghostRecipe.inputs();
                    for (int i = 0; i < inputs.size() && i < FabricatorMenu.INPUT_SLOT_COUNT; i++) {
                        List<ItemStack> variants = inputs.get(i);
                        if (variants.isEmpty()) {
                            continue;
                        }

                        if (!this.menu.slots.get(FabricatorMenu.INPUT_SLOT_START + i).getItem().isEmpty()) {
                            continue;
                        }

                        int slotX = this.leftPos + INPUT_GRID_X + (i % 3) * 18;
                        int slotY = this.topPos + INPUT_GRID_Y + (i / 3) * 18;
                        if (mouseX >= slotX && mouseX < slotX + 16 && mouseY >= slotY && mouseY < slotY + 16) {
                            FabricatorTooltip.renderItemStackTooltip(graphics, this.font, getCyclingVariant(variants), mouseX, mouseY);
                            shown = true;
                            break;
                        }
                    }
                }

                if (!shown && this.menu.slots.get(FabricatorMenu.OUTPUT_SLOT_INDEX).getItem().isEmpty()) {
                    ItemStack outStack = this.ghostRecipe.output();
                    int outX = this.leftPos + OUTPUT_SLOT_X;
                    int outY = this.topPos + OUTPUT_SLOT_Y;
                    if (!outStack.isEmpty() && mouseX >= outX && mouseX < outX + 16 && mouseY >= outY && mouseY < outY + 16) {
                        FabricatorTooltip.renderItemStackTooltip(graphics, this.font, outStack, mouseX, mouseY);
                    }
                }
            }
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();

        this.ghostCycleTicks++;

        if (this.craftButton == null) {
            return;
        }

        if (this.menu.isCrafting()) {
            this.waitingForCraftStart = false;
            this.craftButton.active = false;
            return;
        }

        if (this.waitingForCraftStart) {
            this.waitTicks++;
            if (this.waitTicks < 10) {
                this.craftButton.active = false;
                return;
            }
            this.waitingForCraftStart = false;
        }

        ClientRecipeCacheEvents.RecipeEntry gridMatch = findMatchingRecipeFromGrid();
        this.craftButton.active = gridMatch != null && this.menu.canOutputFit(gridMatch.output());

        boolean outputHasItem = !this.menu.slots.get(FabricatorMenu.OUTPUT_SLOT_INDEX).getItem().isEmpty();
        if (outputHasItem) {
            if (this.ghostOutputOnly) {
                this.ghostRecipe = null;
                this.ghostOutputOnly = false;
            }
            return;
        }

        if (this.ghostClickLockTicks > 0) {
            this.ghostClickLockTicks--;
            return;
        }

        if (gridMatch != null) {
            this.ghostRecipe = gridMatch;
            this.ghostOutputOnly = true;
        } else if (this.ghostOutputOnly) {
            this.ghostRecipe = null;
            this.ghostOutputOnly = false;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        this.scrolling = false;

        int button = event.button();

        // Click on ScrollBar
        if (button == 0 || button == 1) {
            int scrollAbsX = this.leftPos + SCROLL_X;
            int scrollAbsY = this.topPos + SCROLL_Y;
            if (isScrollBarActive()
                    && event.x() >= scrollAbsX && event.x() < scrollAbsX + SCROLL_WIDTH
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

        // Click on button in Recipe Grid
        int listAbsX = this.leftPos + LIST_X;
        int listAbsY = this.topPos + LIST_Y;
        List<ClientRecipeCacheEvents.RecipeEntry> recipes = getSortedRecipes();
        int startIdx = this.startIndex * RECIPE_COLS;
        int visibleCount = Math.min(recipes.size() - startIdx, BOOK_PER_PAGE);

        for (int i = 0; i < visibleCount; i++) {
            int col = i % RECIPE_COLS;
            int row = i / RECIPE_COLS;
            int btnX = listAbsX + RECIPE_GAP + col * RECIPE_STEP;
            int btnY = listAbsY + RECIPE_GAP + row * RECIPE_STEP;

            if (event.x() >= btnX && event.x() < btnX + RECIPE_BTN_SIZE
                    && event.y() >= btnY && event.y() < btnY + RECIPE_BTN_SIZE) {
                ClientRecipeCacheEvents.RecipeEntry entry = recipes.get(startIdx + i);
                if (this.minecraft != null) {
                    this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
                }

                if (this.menu.isCrafting()) {
                    return true;
                }

                this.ghostRecipe = entry;
                this.ghostOutputOnly = canCraftRecipe(entry);
                this.ghostClickLockTicks = 6;

                if (this.minecraft != null && this.minecraft.getConnection() != null) {
                    this.minecraft.getConnection().send(
                        new FillFabricatorRecipePayload(entry.id(), event.hasShiftDown())
                    );
                }
                return true;
            }
        }

        // Click on Upgrade toggle button
        if (button == 0 || button == 1) {
            int btnX = this.leftPos + UPGRADE_BTN_X;
            int btnY = this.topPos + UPGRADE_BTN_Y;
            if (event.x() >= btnX && event.x() < btnX + UPGRADE_BTN_WIDTH
                    && event.y() >= btnY && event.y() < btnY + UPGRADE_BTN_HEIGHT) {
                if (this.minecraft != null) {
                    this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
                }
                this.menu.setUpgradesOpen(!this.menu.isUpgradesOpen());
                if (this.minecraft != null && this.minecraft.gameMode != null) {
                    this.minecraft.gameMode.handleInventoryButtonClick(
                        this.menu.containerId,
                        FabricatorMenu.TOGGLE_UPGRADES_BUTTON_ID
                    );
                }
                return true;
            }
        }

        // Click on auto-craft checkbox
        if (button == 0 || button == 1) {
            int cbX = this.leftPos + CHECKBOX_X;
            int cbY = this.topPos + CHECKBOX_Y;
            if (event.x() >= cbX && event.x() < cbX + CHECKBOX_SIZE
                    && event.y() >= cbY && event.y() < cbY + CHECKBOX_SIZE) {
                if (this.minecraft != null) {
                    this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
                }
                if (this.minecraft != null && this.minecraft.gameMode != null) {
                    this.minecraft.gameMode.handleInventoryButtonClick(
                        this.menu.containerId,
                        FabricatorMenu.TOGGLE_AUTO_CRAFT_BUTTON_ID
                    );
                }
                return true;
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
            boolean inList = mouseX >= this.leftPos + LIST_X && mouseX < this.leftPos + LIST_X + LIST_WIDTH
                && mouseY >= this.topPos + LIST_Y && mouseY < this.topPos + LIST_Y + LIST_HEIGHT;
            boolean inScroll = mouseX >= this.leftPos + SCROLL_X && mouseX < this.leftPos + SCROLL_X + SCROLL_WIDTH
                && mouseY >= this.topPos + SCROLL_Y && mouseY < this.topPos + SCROLL_Y + SCROLL_HEIGHT;

            if (inList || inScroll) {
                int offscreenRows = getOffscreenRows();
                float step = (float) scrollY / (float) offscreenRows;
                this.scrollOffs = Math.clamp(this.scrollOffs - step, 0.0F, 1.0F);
                this.startIndex = (int) ((double) (this.scrollOffs * (float) offscreenRows) + 0.5D);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void extractGhostRecipe(GuiGraphicsExtractor graphics) {
        if (this.ghostRecipe == null) {
            return;
        }

        boolean outputHasItem = !this.menu.slots.get(FabricatorMenu.OUTPUT_SLOT_INDEX).getItem().isEmpty();
        if (this.ghostOutputOnly && outputHasItem) {
            this.ghostRecipe = null;
            this.ghostOutputOnly = false;
            return;
        }

        if (!this.ghostOutputOnly && !this.menu.isCrafting()) {
            List<List<ItemStack>> inputs = this.ghostRecipe.inputs();
            for (int i = 0; i < inputs.size() && i < FabricatorMenu.INPUT_SLOT_COUNT; i++) {
                List<ItemStack> variants = inputs.get(i);
                if (variants.isEmpty()) {
                    continue;
                }

                int slotX = this.leftPos + INPUT_GRID_X + (i % 3) * 18;
                int slotY = this.topPos + INPUT_GRID_Y + (i / 3) * 18;

                ItemStack display = getCyclingVariant(variants);

                graphics.fill(slotX, slotY, slotX + 16, slotY + 16, 0x44FF5555);
                graphics.item(display, slotX, slotY);
                graphics.fill(slotX, slotY, slotX + 16, slotY + 16, 0x66424242);
            }
        }

        if (!outputHasItem) {
            ItemStack outputStack = this.ghostRecipe.output();
            if (!outputStack.isEmpty()) {
                int outX = this.leftPos + OUTPUT_SLOT_X;
                int outY = this.topPos + OUTPUT_SLOT_Y;

                int fillX = outX - 4;
                int fillY = outY - 4;
                int fillSize = 24;

                int tintColor = this.ghostOutputOnly ? 0x33FFFFFF : 0x44FF5555;
                graphics.fill(fillX, fillY, fillX + fillSize, fillY + fillSize, tintColor);
                graphics.item(outputStack, outX, outY);
                graphics.fill(fillX, fillY, fillX + fillSize, fillY + fillSize, 0x66424242);
            }
        }
    }

    //#region Recipe Book logic
    private boolean canCraftRecipe(ClientRecipeCacheEvents.RecipeEntry entry) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return false;
        }

        List<ItemStack> available = new ArrayList<>();

        ItemStack carried = this.menu.getCarried();
        if (!carried.isEmpty()) {
            available.add(carried.copy());
        }

        for (int i = FabricatorMenu.INPUT_SLOT_START;
                i < FabricatorMenu.INPUT_SLOT_START + FabricatorMenu.INPUT_SLOT_COUNT;
                i++) {
            ItemStack stack = this.menu.slots.get(i).getItem();
            if (!stack.isEmpty()) {
                available.add(stack.copy());
            }
        }

        var inv = this.minecraft.player.getInventory();
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) {
                available.add(stack.copy());
            }
        }

        for (List<ItemStack> variants : entry.inputs()) {
            if (variants.isEmpty()) {
                continue;
            }

            boolean found = false;
            for (ItemStack stock : available) {
                if (stock.isEmpty() || stock.is(ModItems.DISINTEGRATOR.get())) {
                    continue;
                }
                if (matchesAnyVariant(stock, variants)) {
                    stock.shrink(1);
                    found = true;
                    break;
                }
            }

            if (!found) {
                return false;
            }
        }

        return true;
    }

    private boolean matchesAnyVariant(ItemStack stock, List<ItemStack> variants) {
        for (ItemStack variant : variants) {
            if (ItemStack.isSameItem(stock, variant)) {
                return true;
            }
        }
        return false;
    }

    private List<ClientRecipeCacheEvents.RecipeEntry> getSortedRecipes() {
        List<ClientRecipeCacheEvents.RecipeEntry> raw = ClientRecipeCacheEvents.getMiniSynthesizerRecipes();
        List<ClientRecipeCacheEvents.RecipeEntry> available = new ArrayList<>();
        List<ClientRecipeCacheEvents.RecipeEntry> unavailable = new ArrayList<>();

        for (ClientRecipeCacheEvents.RecipeEntry entry : raw) {
            if (!matchesSearch(entry.output().getHoverName().getString(), this.searchQuery)) {
                continue;
            }

            if (canCraftRecipe(entry)) {
                available.add(entry);
            } else {
                unavailable.add(entry);
            }
        }

        available.addAll(unavailable);
        return available;
    }

    private boolean matchesSearch(String itemName, String query) {
        if (query.isEmpty()) {
            return true;
        }
        String lowerName = itemName.toLowerCase(Locale.ROOT);
        if (query.contains(" ")) {
            return lowerName.contains(query);
        }
        for (String word : lowerName.split("\\s+")) {
            if (word.startsWith(query)) {
                return true;
            }
        }
        return false;
    }

    private ClientRecipeCacheEvents.RecipeEntry findMatchingRecipeFromGrid() {
        List<ItemStack> grid = new ArrayList<>(FabricatorMenu.INPUT_SLOT_COUNT);
        List<ItemStack> nonEmptyGrid = new ArrayList<>();
        for (int i = 0; i < FabricatorMenu.INPUT_SLOT_COUNT; i++) {
            ItemStack s = this.menu.slots.get(FabricatorMenu.INPUT_SLOT_START + i).getItem();
            grid.add(s);
            if (!s.isEmpty()) {
                nonEmptyGrid.add(s);
            }
        }
        if (nonEmptyGrid.isEmpty()) {
            return null;
        }

        // Check repair recipe EnergyShieldItem + ceramite_ingot
        if (nonEmptyGrid.size() == 2) {
            ItemStack shield = ItemStack.EMPTY;
            ItemStack ingot = ItemStack.EMPTY;
            for (ItemStack s : nonEmptyGrid) {
                if (s.getItem() instanceof EnergyShieldItem) {
                    shield = s;
                } else if (s.is(ModItems.CERAMITE_INGOT.get())) {
                    ingot = s;
                }
            }
            if (!shield.isEmpty() && !ingot.isEmpty() && shield.getDamageValue() > 0) {
                ItemStack repaired = shield.copyWithCount(1);
                repaired.setDamageValue(0);
                return new ClientRecipeCacheEvents.RecipeEntry(
                    Identifier.fromNamespaceAndPath(XInTech.MODID, "energy_shield_repair"),
                    List.of(List.of(shield.copyWithCount(1)), List.of(ingot.copyWithCount(1))),
                    repaired,
                    FabricatorRecipe.DEFAULT_ENERGY_COST,
                    FabricatorRecipe.DEFAULT_CRAFTING_TIME,
                    true
                );
            }
        }

        for (ClientRecipeCacheEvents.RecipeEntry entry : ClientRecipeCacheEvents.getMiniSynthesizerRecipes()) {
            if (matchesGridExact(grid, entry.inputs()) || matchesGridShapeless(nonEmptyGrid, entry.inputs())) {
                return entry;
            }
        }

        return null;
    }

    private boolean matchesGridExact(List<ItemStack> grid, List<List<ItemStack>> inputs) {
        for (int i = 0; i < FabricatorMenu.INPUT_SLOT_COUNT; i++) {
            ItemStack slotStack = grid.get(i);
            List<ItemStack> variants = i < inputs.size() ? inputs.get(i) : List.of();

            if (variants.isEmpty()) {
                if (!slotStack.isEmpty()) {
                    return false;
                }
            } else {
                if (slotStack.isEmpty() || !matchesAnyVariant(slotStack, variants)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean matchesGridShapeless(List<ItemStack> nonEmptyGrid, List<List<ItemStack>> inputs) {
        List<List<ItemStack>> required = new ArrayList<>();
        for (List<ItemStack> variants : inputs) {
            if (!variants.isEmpty()) {
                required.add(variants);
            }
        }

        if (nonEmptyGrid.size() != required.size()) {
            return false;
        }

        boolean[] used = new boolean[nonEmptyGrid.size()];
        for (List<ItemStack> variants : required) {
            boolean found = false;
            for (int i = 0; i < nonEmptyGrid.size(); i++) {
                if (!used[i] && matchesAnyVariant(nonEmptyGrid.get(i), variants)) {
                    used[i] = true;
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    private ItemStack getCyclingVariant(List<ItemStack> variants) {
        if (variants.size() == 1) {
            return variants.get(0);
        }
        int index = (this.ghostCycleTicks / 10) % variants.size();
        return variants.get(index);
    }
    //#endregion
}
