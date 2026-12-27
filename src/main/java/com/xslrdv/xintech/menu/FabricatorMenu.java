package com.xslrdv.xintech.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.item.UpgradeItem;
import com.xslrdv.xintech.recipe.FabricatorRecipe;
import com.xslrdv.xintech.recipe.FabricatorRecipeInput;
import com.xslrdv.xintech.recipe.FabricatorShapedRecipe;
import com.xslrdv.xintech.recipe.FabricatorShapelessRecipe;
import com.xslrdv.xintech.registry.ModBlocks;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.registry.ModMenus;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

public class FabricatorMenu extends AbstractContainerMenu {

    public static final int UPGRADE_SLOT_X = 297;
    public static final int UPGRADE_ENERGY_SLOT_Y = 23;
    public static final int UPGRADE_SPEED_SLOT_Y = 41;
    public static final int UPGRADE_SOUND_SLOT_Y = 59;

    public static final int ENERGY_SLOT_X = 269;
    public static final int ENERGY_SLOT_Y = 58;
    public static final int INPUT_GRID_X = 125;
    public static final int INPUT_GRID_Y = 22;
    public static final int OUTPUT_SLOT_X = 215;
    public static final int OUTPUT_SLOT_Y = 31;

    public static final int ENERGY_SLOT_INDEX = 0;
    public static final int INPUT_SLOT_START = 1;
    public static final int INPUT_SLOT_COUNT = 9;
    public static final int OUTPUT_SLOT_INDEX = INPUT_SLOT_START + INPUT_SLOT_COUNT;
    public static final int UPGRADE_SLOT_START = OUTPUT_SLOT_INDEX + 1;
    public static final int UPGRADE_SLOT_COUNT = FabricatorBlockEntity.UPGRADE_SLOTS;

    public static final int UPGRADE_ENERGY_SLOT_INDEX = UPGRADE_SLOT_START;
    public static final int UPGRADE_SPEED_SLOT_INDEX = UPGRADE_SLOT_START + 1;
    public static final int UPGRADE_SOUND_SLOT_INDEX = UPGRADE_SLOT_START + 2;

    private static final int CONTAINER_SLOTS = UPGRADE_SLOT_START + UPGRADE_SLOT_COUNT;

    public static final int CRAFT_BUTTON_ID = 0;
    public static final int TOGGLE_UPGRADES_BUTTON_ID = 1;
    public static final int TOGGLE_AUTO_CRAFT_BUTTON_ID = 2;
    public static final int CRAFT_LOOP_BUTTON_ID = 3;

    private final Player player;
    private final Container chargeContainer;
    private final Container inputContainer;
    private final Container outputContainer;
    private final Container upgradeContainer;
    private final ContainerData data;
    private final @Nullable FabricatorBlockEntity blockEntity;
    private final ContainerLevelAccess access;

    private ItemStack currentPreview = ItemStack.EMPTY;
    private int currentMaxProcess = FabricatorRecipe.DEFAULT_CRAFTING_TIME;
    private boolean upgradesOpen = false;

    private int syncedEnergy = 0;
    private int syncedCapacity = FabricatorBlockEntity.CAPACITY;
    private int syncedProcess = 0;
    private int syncedMaxProcess = FabricatorRecipe.DEFAULT_CRAFTING_TIME;
    private boolean syncedIsCrafting = false;
    private boolean syncedCanCraft = false;
    private boolean syncedAutoCraft = false;

    // Client
    public FabricatorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
            containerId,
            playerInventory,
            new SimpleContainer(1),
            new SimpleContainer(INPUT_SLOT_COUNT),
            new SimpleContainer(1),
            new SimpleContainer(UPGRADE_SLOT_COUNT),
            null,
            ContainerLevelAccess.NULL
        );
    }

    // Server (block only)
    public FabricatorMenu(int containerId, Inventory playerInventory, FabricatorBlockEntity blockEntity) {
        this(
            containerId,
            playerInventory,
            blockEntity.getChargeContainer(),
            blockEntity.getInputContainer(),
            blockEntity.getOutputContainer(),
            blockEntity.getUpgradeContainer(),
            blockEntity,
            ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
        );
    }

    private FabricatorMenu(
            int containerId,
            Inventory playerInventory,
            Container chargeContainer,
            Container inputContainer,
            Container outputContainer,
            Container upgradeContainer,
            @Nullable FabricatorBlockEntity blockEntity,
            ContainerLevelAccess access
    ) {
        super(ModMenus.FABRICATOR.get(), containerId);
        this.player = playerInventory.player;
        this.chargeContainer = chargeContainer;
        this.inputContainer = inputContainer;
        this.outputContainer = outputContainer;
        this.upgradeContainer = upgradeContainer;
        this.blockEntity = blockEntity;
        this.access = access;

        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                boolean client = player.level().isClientSide();
                int energy = client ? syncedEnergy : readEnergy();
                int capacity = client ? syncedCapacity : getEnergyCapacity();
                int process = client ? syncedProcess : (blockEntity != null ? blockEntity.getProcessProgress() : 0);
                int maxProcess = client ? syncedMaxProcess : (blockEntity != null ? blockEntity.getMaxProcess() : currentMaxProcess);
                boolean crafting = client ? syncedIsCrafting : (blockEntity != null && blockEntity.isCrafting());

                return switch (index) {
                    case 0 -> energy & 0xFFFF;
                    case 1 -> (energy >>> 16) & 0xFFFF;
                    case 2 -> capacity & 0xFFFF;
                    case 3 -> (capacity >>> 16) & 0xFFFF;
                    case 4 -> process;
                    case 5 -> maxProcess;
                    case 6 -> crafting ? 1 : 0;
                    case 7 -> (client ? syncedCanCraft : canCraftServer()) ? 1 : 0;
                    case 8 -> (client ? syncedAutoCraft : (blockEntity != null && blockEntity.isAutoCraft())) ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                int part = value & 0xFFFF;
                switch (index) {
                    case 0 -> syncedEnergy = (syncedEnergy & 0xFFFF0000) | part;
                    case 1 -> syncedEnergy = (syncedEnergy & 0x0000FFFF) | (part << 16);
                    case 2 -> syncedCapacity = (syncedCapacity & 0xFFFF0000) | part;
                    case 3 -> syncedCapacity = (syncedCapacity & 0x0000FFFF) | (part << 16);
                    case 4 -> syncedProcess = value;
                    case 5 -> syncedMaxProcess = value;
                    case 6 -> syncedIsCrafting = value != 0;
                    case 7 -> syncedCanCraft = value != 0;
                    case 8 -> syncedAutoCraft = value != 0;
                }
            }

            @Override
            public int getCount() {
                return 9;
            }
        };

        // Energy slot
        this.addSlot(new Slot(this.chargeContainer, ENERGY_SLOT_INDEX, ENERGY_SLOT_X, ENERGY_SLOT_Y, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return hasEnergyCapability(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Input grid 3x3
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int slotIndex = col + row * 3;
                this.addSlot(new Slot(
                    this.inputContainer,
                    slotIndex,
                    INPUT_GRID_X + col * 18,
                    INPUT_GRID_Y + row * 18,
                    Slot.Section.INPUT
                ));
            }
        }

        // Output slot
        this.addSlot(new Slot(this.outputContainer, 0, OUTPUT_SLOT_X, OUTPUT_SLOT_Y, Slot.Section.RESULT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Upgrade slots: 0 = Energy, 1 = Speed, 2 = Sound
        this.addSlot(new Slot(this.upgradeContainer, 0, UPGRADE_SLOT_X, UPGRADE_ENERGY_SLOT_Y, Slot.Section.CONTAINER) {
            @Override
            public boolean isActive() {
                return upgradesOpen;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return upgradesOpen && isEnergyUpgrade(stack);
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return stack.getItem() instanceof UpgradeItem upgrade ? upgrade.getMaxInstalledCount() : 1;
            }
        });

        this.addSlot(new Slot(this.upgradeContainer, 1, UPGRADE_SLOT_X, UPGRADE_SPEED_SLOT_Y, Slot.Section.CONTAINER) {
            @Override
            public boolean isActive() {
                return upgradesOpen;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return upgradesOpen && isSpeedUpgrade(stack);
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return stack.getItem() instanceof UpgradeItem upgrade ? upgrade.getMaxInstalledCount() : 1;
            }
        });

        this.addSlot(new Slot(this.upgradeContainer, 2, UPGRADE_SLOT_X, UPGRADE_SOUND_SLOT_Y, Slot.Section.CONTAINER) {
            @Override
            public boolean isActive() {
                return upgradesOpen;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return upgradesOpen && isSoundUpgrade(stack);
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return stack.getItem() instanceof UpgradeItem upgrade ? upgrade.getMaxInstalledCount() : 1;
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(this.data);

        updateRecipePreview();
    }

    private Optional<RecipeHolder<FabricatorRecipe>> findRecipe() {
        if (this.blockEntity != null && this.player.level() instanceof ServerLevel serverLevel) {
            return this.blockEntity.findRecipe(serverLevel);
        }
        return Optional.empty();
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, ContainerInput containerInput, Player player) {
        super.clicked(slotIndex, buttonNum, containerInput, player);

        if (!this.player.level().isClientSide() && this.blockEntity != null && this.blockEntity.isCrafting()) {
            boolean touchedInput = slotIndex >= INPUT_SLOT_START && slotIndex < INPUT_SLOT_START + INPUT_SLOT_COUNT;
            boolean touchedUpgrade = slotIndex >= UPGRADE_SLOT_START && slotIndex < UPGRADE_SLOT_START + UPGRADE_SLOT_COUNT;

            if (touchedInput || touchedUpgrade) {
                this.blockEntity.cancelCraft();
                updateRecipePreview();
            }
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (this.player.level().isClientSide()) {
            return;
        }

        if (container == this.inputContainer || container == this.upgradeContainer) {
            if (this.blockEntity != null && this.blockEntity.isCrafting()) {
                this.blockEntity.cancelCraft();
            }
            if (container == this.upgradeContainer && this.blockEntity != null) {
                int current = readEnergy();
                int cap = getEnergyCapacity();
                if (current > cap) {
                    this.blockEntity.setStoredEnergy(cap);
                }
            }
            updateRecipePreview();
        }
    }

    private void updateRecipePreview() {
        if (this.player.level().isClientSide() || this.blockEntity == null) {
            return;
        }

        Optional<RecipeHolder<FabricatorRecipe>> match = findRecipe();
        if (match.isPresent()) {
            FabricatorRecipe recipe = match.get().value();
            FabricatorRecipeInput input = FabricatorRecipeInput.fromContainer(this.inputContainer);
            this.currentPreview = recipe.assemble(input);
            if (!this.blockEntity.isCrafting()) {
                int maxTime = getModifiedCraftingTime(recipe.craftingTime());
                this.currentMaxProcess = maxTime;
                this.blockEntity.setMaxProcess(maxTime);
            }
        } else {
            this.currentPreview = ItemStack.EMPTY;
            this.currentMaxProcess = FabricatorRecipe.DEFAULT_CRAFTING_TIME;
            if (this.blockEntity.isCrafting()) {
                this.blockEntity.cancelCraft();
            } else {
                this.blockEntity.setMaxProcess(this.currentMaxProcess);
            }
        }
    }

    public ItemStack getPreviewResult() {
        return this.currentPreview;
    }

    public int getEnergyCapacity() {
        return FabricatorBlockEntity.CAPACITY
            + getEnergyUpgradeCount() * FabricatorBlockEntity.ENERGY_PER_UPGRADE;
    }

    public static boolean hasEnergyCapability(ItemStack stack) {
        if (stack.isEmpty()) return false;
        EnergyHandler handler = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
        return handler != null && handler.getCapacityAsLong() > 0;
    }

    public int getEnergy() {
        return this.player.level().isClientSide() ? this.syncedEnergy : readEnergy();
    }

    public int getMaxEnergy() {
        if (!this.player.level().isClientSide()) {
            return getEnergyCapacity();
        }
        return this.syncedCapacity > 0 ? this.syncedCapacity : getEnergyCapacity();
    }

    public int getEnergyScaled(int pixels) {
        int max = getMaxEnergy();
        int energy = getEnergy();
        if (max <= 0 || energy <= 0) return 0;
        return Math.min(pixels, Math.round((float) energy * pixels / (float) max));
    }

    private int readEnergy() {
        return this.blockEntity != null ? this.blockEntity.getStoredEnergy() : 0;
    }

    public int getProcessScaled(int pixels) {
        int progress = getProcessProgress();
        int max = getMaxProcess();
        if (max <= 0 || progress <= 0) return 0;
        return Math.min(pixels, Math.round((float) progress * pixels / (float) max));
    }

    public boolean isCrafting() {
        if (this.player.level().isClientSide()) {
            return this.syncedIsCrafting;
        }
        return this.blockEntity != null && this.blockEntity.isCrafting();
    }

    public boolean isAutoCraft() {
        if (this.player.level().isClientSide()) {
            return this.syncedAutoCraft;
        }
        return this.blockEntity != null && this.blockEntity.isAutoCraft();
    }

    public boolean canOutputFit(ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }
        ItemStack output = this.outputContainer.getItem(0);
        return output.isEmpty()
            || (ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize());
    }

    private boolean canCraftServer() {
        if (this.blockEntity == null || this.blockEntity.isCrafting()) {
            return false;
        }
        ItemStack preview = getPreviewResult();
        return !preview.isEmpty() && canOutputFit(preview);
    }

    public boolean canCraft() {
        if (this.player.level().isClientSide()) {
            return !this.syncedIsCrafting && this.syncedCanCraft;
        }
        return canCraftServer();
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId == TOGGLE_UPGRADES_BUTTON_ID) {
            this.upgradesOpen = !this.upgradesOpen;
            return true;
        }
        if (buttonId == TOGGLE_AUTO_CRAFT_BUTTON_ID) {
            if (!player.level().isClientSide() && this.blockEntity != null) {
                this.blockEntity.setAutoCraft(!this.blockEntity.isAutoCraft());
                this.broadcastChanges();
            }
            return true;
        }
        if (buttonId == CRAFT_BUTTON_ID || buttonId == CRAFT_LOOP_BUTTON_ID) {
            if (!player.level().isClientSide() && this.blockEntity != null) {
                if (this.blockEntity.isCrafting()) {
                    return false;
                }

                Optional<RecipeHolder<FabricatorRecipe>> match = findRecipe();
                if (match.isEmpty()) {
                    return false;
                }

                FabricatorRecipe recipe = match.get().value();
                if (readEnergy() < recipe.energyCost()) {
                    return false;
                }

                ItemStack result = recipe.result().create();
                if (!canOutputFit(result)) {
                    return false;
                }

                this.blockEntity.startCraft(recipe, buttonId == CRAFT_LOOP_BUTTON_ID);
                this.broadcastChanges();
            }
            return true;
        }
        return super.clickMenuButton(player, buttonId);
    }

    public int getProcessProgress() {
        if (this.player.level().isClientSide()) {
            return this.syncedProcess;
        }
        return this.blockEntity != null ? this.blockEntity.getProcessProgress() : 0;
    }

    public int getMaxProcess() {
        if (this.player.level().isClientSide()) {
            return this.syncedMaxProcess;
        }
        return this.blockEntity != null ? this.blockEntity.getMaxProcess() : this.currentMaxProcess;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide() && this.blockEntity != null) {
            this.blockEntity.setChanged();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (index < CONTAINER_SLOTS) {
            if (!moveItemStackTo(sourceStack, CONTAINER_SLOTS, CONTAINER_SLOTS + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!moveItemStackTo(sourceStack, INPUT_SLOT_START, INPUT_SLOT_START + INPUT_SLOT_COUNT, false)) {
                if (index < CONTAINER_SLOTS + 27) {
                    if (!moveItemStackTo(sourceStack, CONTAINER_SLOTS + 27, CONTAINER_SLOTS + 36, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < CONTAINER_SLOTS + 36) {
                    if (!moveItemStackTo(sourceStack, CONTAINER_SLOTS, CONTAINER_SLOTS + 27, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.FABRICATOR.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(
                    playerInventory,
                    l + i * 9 + 9,
                    125 + l * 18,
                    105 + i * 18,
                    Slot.Section.INVENTORY
                ));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(
                playerInventory,
                i,
                125 + i * 18,
                163,
                Slot.Section.HOTBAR
            ));
        }
    }

    public void fillRecipeFromInventory(Player player, Identifier recipeId, boolean shiftDown) {
        if (!(player.level() instanceof ServerLevel serverLevel) || this.blockEntity == null) {
            return;
        }

        if (this.blockEntity.isCrafting()) {
            this.blockEntity.cancelCraft();
        }

        ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(Registries.RECIPE, recipeId);
        Optional<RecipeHolder<?>> rawHolder = serverLevel.recipeAccess().byKey(recipeKey);
        if (rawHolder.isEmpty() || !(rawHolder.get().value() instanceof FabricatorRecipe recipe)) {
            this.inputContainer.setChanged();
            updateRecipePreview();
            this.broadcastChanges();
            return;
        }

        List<Optional<Ingredient>> slotsToFill = new ArrayList<>(INPUT_SLOT_COUNT);
        for (int i = 0; i < INPUT_SLOT_COUNT; i++) {
            slotsToFill.add(Optional.empty());
        }

        if (recipe instanceof FabricatorShapedRecipe shaped) {
            var pattern = shaped.pattern();
            int w = pattern.width();
            int h = pattern.height();
            List<Optional<Ingredient>> raw = pattern.ingredients();

            int offsetX = (3 - w) / 2;
            int offsetY = (3 - h) / 2;

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int rawIndex = x + y * w;
                    int targetIndex = (x + offsetX) + (y + offsetY) * 3;
                    slotsToFill.set(targetIndex, raw.get(rawIndex));
                }
            }
        } else if (recipe instanceof FabricatorShapelessRecipe shapeless) {
            List<Ingredient> ings = shapeless.ingredients();
            for (int i = 0; i < ings.size() && i < INPUT_SLOT_COUNT; i++) {
                slotsToFill.set(i, Optional.of(ings.get(i)));
            }
        }

        // Check, does the current recipe in the grid match the one that was clicked on
        boolean sameRecipeInGrid = true;
        int smallestInGrid = Integer.MAX_VALUE;
        for (int i = 0; i < INPUT_SLOT_COUNT; i++) {
            Optional<Ingredient> optIng = slotsToFill.get(i);
            ItemStack current = this.inputContainer.getItem(i);
            if (optIng.isEmpty()) {
                if (!current.isEmpty()) {
                    sameRecipeInGrid = false;
                    break;
                }
            } else {
                if (current.isEmpty() || current.is(ModItems.DISINTEGRATOR.get()) || !optIng.get().test(current)) {
                    sameRecipeInGrid = false;
                    break;
                }
                smallestInGrid = Math.min(smallestInGrid, current.getCount());
            }
        }

        // Clean the grid and output slot (return items to inventory)
        for (int i = 0; i < INPUT_SLOT_COUNT; i++) {
            ItemStack existing = this.inputContainer.removeItemNoUpdate(i);
            if (!existing.isEmpty()) {
                this.moveItemStackTo(existing, CONTAINER_SLOTS, CONTAINER_SLOTS + 36, false);
                if (!existing.isEmpty()) {
                    player.drop(existing, false, Prediction.SERVER_ONLY);
                }
            }
        }

        ItemStack outputExisting = this.outputContainer.removeItemNoUpdate(0);
        if (!outputExisting.isEmpty()) {
            this.moveItemStackTo(outputExisting, CONTAINER_SLOTS, CONTAINER_SLOTS + 36, false);
            if (!outputExisting.isEmpty()) {
                player.drop(outputExisting, false, Prediction.SERVER_ONLY);
            }
            this.outputContainer.setChanged();
        }

        int maxCrafts = calculateMaxCrafts(slotsToFill);
        if (maxCrafts <= 0) {
            this.inputContainer.setChanged();
            updateRecipePreview();
            this.broadcastChanges();
            return;
        }

        int targetPerSlot;
        if (shiftDown) {
            targetPerSlot = maxCrafts;
        } else if (sameRecipeInGrid && smallestInGrid != Integer.MAX_VALUE) {
            targetPerSlot = Math.min(smallestInGrid + 1, maxCrafts);
        } else {
            targetPerSlot = 1;
        }

        for (int slotIndex = 0; slotIndex < slotsToFill.size() && slotIndex < INPUT_SLOT_COUNT; slotIndex++) {
            Optional<Ingredient> optIng = slotsToFill.get(slotIndex);
            if (optIng.isEmpty()) {
                continue;
            }
            Ingredient ingredient = optIng.get();

            int needed = targetPerSlot;
            ItemStack slotStack = ItemStack.EMPTY;

            for (int invSlot = CONTAINER_SLOTS; invSlot < CONTAINER_SLOTS + 36 && needed > 0; invSlot++) {
                Slot playerSlot = this.slots.get(invSlot);
                ItemStack invStack = playerSlot.getItem();
                if (invStack.isEmpty() || invStack.is(ModItems.DISINTEGRATOR.get()) || !ingredient.test(invStack)) {
                    continue;
                }

                if (!slotStack.isEmpty() && !ItemStack.isSameItemSameComponents(slotStack, invStack)) {
                    continue;
                }

                int maxStack = Math.min(invStack.getMaxStackSize(), this.inputContainer.getMaxStackSize());
                int canFit = slotStack.isEmpty() ? maxStack : maxStack - slotStack.getCount();
                if (canFit <= 0) {
                    break;
                }

                int toTake = Math.min(Math.min(needed, invStack.getCount()), canFit);
                ItemStack taken = invStack.split(toTake);

                if (slotStack.isEmpty()) {
                    slotStack = taken;
                } else {
                    slotStack.grow(taken.getCount());
                }

                needed -= taken.getCount();
                playerSlot.setChanged();
            }

            if (!slotStack.isEmpty()) {
                this.inputContainer.setItem(slotIndex, slotStack);
            }
        }

        this.inputContainer.setChanged();
        updateRecipePreview();
        this.broadcastChanges();
    }


    private int calculateMaxCrafts(List<Optional<Ingredient>> slotsToFill) {
        List<ItemStack> sim = new ArrayList<>();
        for (int invSlot = CONTAINER_SLOTS; invSlot < CONTAINER_SLOTS + 36; invSlot++) {
            ItemStack s = this.slots.get(invSlot).getItem();
            if (!s.isEmpty()) {
                sim.add(s.copy());
            }
        }

        int maxCrafts = 0;
        int limit = 64;

        for (int round = 1; round <= limit; round++) {
            for (int i = 0; i < slotsToFill.size() && i < INPUT_SLOT_COUNT; i++) {
                Optional<Ingredient> optIng = slotsToFill.get(i);
                if (optIng.isEmpty()) {
                    continue;
                }
                Ingredient ing = optIng.get();

                boolean found = false;
                for (ItemStack stock : sim) {
                    if (stock.isEmpty() || stock.is(ModItems.DISINTEGRATOR.get()) || !ing.test(stock)) {
                        continue;
                    }
                    if (round > stock.getMaxStackSize()) {
                        continue;
                    }
                    stock.shrink(1);
                    found = true;
                    break;
                }

                if (!found) {
                    return maxCrafts;
                }
            }
            maxCrafts = round;
        }

        return maxCrafts;
    }

    public static boolean isEnergyUpgrade(ItemStack stack) {
        return stack.is(ModItems.ENERGY_UPGRADE.get());
    }

    public static boolean isSpeedUpgrade(ItemStack stack) {
        return stack.is(ModItems.SPEED_UPGRADE.get());
    }

    public static boolean isSoundUpgrade(ItemStack stack) {
        return stack.is(ModItems.SOUND_UPGRADE.get());
    }

    public boolean isUpgradesOpen() {
        return this.upgradesOpen;
    }

    public void setUpgradesOpen(boolean open) {
        this.upgradesOpen = open;
    }

    public Container getUpgradeContainer() {
        return this.upgradeContainer;
    }

    public int getEnergyUpgradeCount() {
        ItemStack stack = this.upgradeContainer.getItem(0);
        if (stack.isEmpty() || !isEnergyUpgrade(stack)) {
            return 0;
        }
        return Math.min(stack.getCount(), FabricatorBlockEntity.MAX_ENERGY_UPGRADES);
    }

    public int getSpeedUpgradeCount() {
        ItemStack stack = this.upgradeContainer.getItem(1);
        if (stack.isEmpty() || !isSpeedUpgrade(stack)) {
            return 0;
        }
        return stack.getCount();
    }

    public int getModifiedCraftingTime(int baseTime) {
        int count = getSpeedUpgradeCount();
        if (count <= 0) {
            return baseTime;
        }
        float timeMultiplier = Math.max(0.05F, 1.0F - count * 0.20F);
        return Math.max(1, Math.round(baseTime * timeMultiplier));
    }
}
