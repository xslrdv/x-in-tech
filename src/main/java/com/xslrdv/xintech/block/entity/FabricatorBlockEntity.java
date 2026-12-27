package com.xslrdv.xintech.block.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.xslrdv.xintech.block.FabricatorBlock;
import com.xslrdv.xintech.client.sound.FabricatorSoundHelper;
import com.xslrdv.xintech.item.EnergyCellItem;
import com.xslrdv.xintech.item.FabricatorItem;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.recipe.FabricatorRecipe;
import com.xslrdv.xintech.recipe.FabricatorRecipeInput;
import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.registry.ModRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class FabricatorBlockEntity extends BlockEntity {
    public static final int CAPACITY = 10_000;
    public static final int ENERGY_PER_UPGRADE = 10_000;
    public static final int MAX_ENERGY_UPGRADES = 4;
    public static final int MAX_INSERT = 50;
    public static final int UPGRADE_SLOTS = 3;
    private static final int MAX_CHARGE_PER_TICK = 100;
    private static final int COMPLETE_HOLD_TICKS = 2;

    private final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(
        CAPACITY + ENERGY_PER_UPGRADE * MAX_ENERGY_UPGRADES,
        MAX_INSERT,
        0
    ) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            FabricatorBlockEntity.this.setChanged();
        }
    };

    private final SimpleContainer chargeContainer = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            FabricatorBlockEntity.this.setChanged();
        }
    };

    private final SimpleContainer inputContainer = new SimpleContainer(9) {
        @Override
        public void setChanged() {
            super.setChanged();
            FabricatorBlockEntity.this.setChanged();
        }
    };

    private final SimpleContainer outputContainer = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            FabricatorBlockEntity.this.setChanged();
        }
    };

    private final SimpleContainer upgradeContainer = new SimpleContainer(UPGRADE_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            clampEnergyToCapacity();
            FabricatorBlockEntity.this.setChanged();
        }
    };

    private boolean isCrafting = false;
    private int processProgress = 0;
    private int currentMaxProcess = FabricatorRecipe.DEFAULT_CRAFTING_TIME;
    private @Nullable FabricatorRecipe activeRecipe = null;

    private boolean autoCraft = false;

    private @Nullable Object clientSound = null;

    public FabricatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FABRICATOR.get(), pos, state);
    }

    public EnergyHandler getEnergyStorage() {
        return this.energyStorage;
    }

    public SimpleContainer getChargeContainer() {
        return this.chargeContainer;
    }

    public SimpleContainer getInputContainer() {
        return this.inputContainer;
    }

    public SimpleContainer getOutputContainer() {
        return this.outputContainer;
    }

    public SimpleContainer getUpgradeContainer() {
        return this.upgradeContainer;
    }

    public int getStoredEnergy() {
        return this.energyStorage.getAmountAsInt();
    }

    public boolean isCrafting() {
        return this.isCrafting;
    }

    public int getProcessProgress() {
        return this.processProgress;
    }

    public int getMaxProcess() {
        return this.currentMaxProcess;
    }

    public void setMaxProcess(int maxProcess) {
        this.currentMaxProcess = maxProcess;
    }

    public int getEnergyUpgradeCount() {
        ItemStack stack = this.upgradeContainer.getItem(0);
        if (stack.isEmpty() || !stack.is(ModItems.ENERGY_UPGRADE.get())) {
            return 0;
        }
        return Math.min(stack.getCount(), MAX_ENERGY_UPGRADES);
    }

    public int getSpeedUpgradeCount() {
        ItemStack stack = this.upgradeContainer.getItem(1);
        if (stack.isEmpty() || !stack.is(ModItems.SPEED_UPGRADE.get())) {
            return 0;
        }
        return stack.getCount();
    }

    public boolean hasSoundUpgrade() {
        ItemStack stack = this.upgradeContainer.getItem(2);
        return !stack.isEmpty() && stack.is(ModItems.SOUND_UPGRADE.get());
    }

    public int getModifiedCraftingTime(int baseTime) {
        int count = getSpeedUpgradeCount();
        if (count <= 0) {
            return baseTime;
        }
        float timeMultiplier = Math.max(0.05F, 1.0F - count * 0.20F);
        return Math.max(1, Math.round(baseTime * timeMultiplier));
    }

    public int getEnergyCapacity() {
        return CAPACITY + getEnergyUpgradeCount() * ENERGY_PER_UPGRADE;
    }

    private void clampEnergyToCapacity() {
        int cap = getEnergyCapacity();
        if (this.energyStorage.getAmountAsInt() > cap) {
            this.energyStorage.set(cap);
        }
    }

    public void setStoredEnergy(int energy) {
        int clamped = Math.clamp(energy, 0, getEnergyCapacity());
        if (this.energyStorage.getAmountAsInt() != clamped) {
            this.energyStorage.set(clamped);
            this.setChanged();
        }
    }

    private void setWorkingState(boolean working) {
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            if (state.hasProperty(FabricatorBlock.WORKING) && state.getValue(FabricatorBlock.WORKING) != working) {
                this.level.setBlock(this.worldPosition, state.setValue(FabricatorBlock.WORKING, working), 3);
            }
        }
    }

    public Optional<RecipeHolder<FabricatorRecipe>> findRecipe(ServerLevel serverLevel) {
        FabricatorRecipeInput input = FabricatorRecipeInput.fromContainer(this.inputContainer);
        return serverLevel.recipeAccess().getRecipeFor(
            ModRecipes.FABRICATOR_TYPE.get(),
            input,
            serverLevel
        );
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

    public void startCraft(FabricatorRecipe recipe, boolean autoCraft) {
        this.activeRecipe = recipe;
        this.currentMaxProcess = getModifiedCraftingTime(recipe.craftingTime());
        this.processProgress = 0;
        this.isCrafting = true;
        if (autoCraft) {
            this.autoCraft = true;
        }
        this.setWorkingState(!this.hasSoundUpgrade());
        this.setChanged();
    }

    public void startCraft(FabricatorRecipe recipe) {
        startCraft(recipe, false);
    }

    public void cancelCraft() {
        if (this.isCrafting || this.processProgress != 0 || this.activeRecipe != null) {
            this.isCrafting = false;
            this.processProgress = 0;
            this.activeRecipe = null;
            this.setWorkingState(false);
            this.setChanged();
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, FabricatorBlockEntity be) {
        boolean shouldPlay = state.hasProperty(FabricatorBlock.WORKING)
            && state.getValue(FabricatorBlock.WORKING);

        if (shouldPlay) {
            if (be.clientSound == null || FabricatorSoundHelper.isStopped(be.clientSound)) {
                be.clientSound = FabricatorSoundHelper.play(be);
            }
        } else if (be.clientSound != null) {
            FabricatorSoundHelper.stop(be.clientSound);
            be.clientSound = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level != null && this.level.isClientSide() && this.clientSound != null) {
            FabricatorSoundHelper.stop(this.clientSound);
            this.clientSound = null;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FabricatorBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        be.chargeFromEnergySlot();

        if (!be.isCrafting) {
            return;
        }

        Optional<RecipeHolder<FabricatorRecipe>> match = be.findRecipe(serverLevel);
        if (match.isEmpty()) {
            be.cancelCraft();
            return;
        }

        FabricatorRecipe currentRecipe = match.get().value();
        if (be.activeRecipe == null) {
            be.activeRecipe = currentRecipe;
        } else if (be.activeRecipe != currentRecipe) {
            be.cancelCraft();
            return;
        }

        be.processProgress++;
        be.setChanged();

        if (be.processProgress >= be.currentMaxProcess + COMPLETE_HOLD_TICKS) {
            FabricatorRecipe recipe = be.activeRecipe;
            be.processProgress = 0;
            be.isCrafting = false;
            be.activeRecipe = null;
            be.finishCraft(serverLevel, recipe);
        }
    }

    private void chargeFromEnergySlot() {
        ItemStack battery = this.chargeContainer.getItem(0);
        if (battery.isEmpty()) return;

        int stored = getStoredEnergy();
        int needed = getEnergyCapacity() - stored;
        if (needed <= 0) return;

        SimpleContainer tempSlot = new SimpleContainer(battery.copy());
        ItemAccess slotAccess = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(tempSlot), 0);
        EnergyHandler handler = slotAccess.getCapability(Capabilities.Energy.ITEM);
        if (handler == null) return;

        int maxTransfer = Math.min(needed, MAX_CHARGE_PER_TICK);
        try (Transaction tx = Transaction.openRoot()) {
            int extracted = handler.extract(maxTransfer, tx);
            if (extracted > 0) {
                setStoredEnergy(stored + extracted);
                tx.commit();
                this.chargeContainer.setItem(0, tempSlot.getItem(0));
                this.chargeContainer.setChanged();
            }
        }
    }

    private void finishCraft(ServerLevel serverLevel, FabricatorRecipe recipe) {
        // Final check to ensure the grid still contains the required items
        Optional<RecipeHolder<FabricatorRecipe>> current = findRecipe(serverLevel);
        if (current.isEmpty() || current.get().value() != recipe) {
            this.setWorkingState(false);
            return;
        }

        int stored = getStoredEnergy();
        if (stored < recipe.energyCost()) {
            this.setWorkingState(false);
            return;
        }

        FabricatorRecipeInput input = FabricatorRecipeInput.fromContainer(this.inputContainer);
        ItemStack result = recipe.assemble(input);
        if (!canOutputFit(result)) {
            this.setWorkingState(false);
            return;
        }

        boolean hasEnergyCell = false;
        int transferredEnergy = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = this.inputContainer.getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof EnergyCellItem) {
                hasEnergyCell = true;
                transferredEnergy += EnergyCellItem.getStoredEnergy(stack);
            }
        }

        for (int i = 0; i < 9; i++) {
            ItemStack stack = this.inputContainer.getItem(i);
            if (!stack.isEmpty()) {
                stack.shrink(1);
                this.inputContainer.setItem(i, stack.isEmpty() ? ItemStack.EMPTY : stack);
            }
        }

        if (hasEnergyCell) {
            if (result.getItem() instanceof FabricatorItem) {
                FabricatorItem.setStoredEnergy(result, transferredEnergy);
            } else if (result.getItem() instanceof DisintegratorItem) {
                DisintegratorItem.setStoredEnergy(result, transferredEnergy);
            }
        }

        ItemStack output = this.outputContainer.getItem(0);
        if (output.isEmpty()) {
            this.outputContainer.setItem(0, result);
        } else {
            output.grow(result.getCount());
        }

        this.inputContainer.setChanged();
        this.outputContainer.setChanged();
        setStoredEnergy(stored - recipe.energyCost());

        if (this.autoCraft) {
            Optional<RecipeHolder<FabricatorRecipe>> next = findRecipe(serverLevel);
            if (next.isPresent()) {
                FabricatorRecipe nextRecipe = next.get().value();
                if (getStoredEnergy() >= nextRecipe.energyCost() && canOutputFit(nextRecipe.result().create())) {
                    startCraft(nextRecipe, true);
                    return;
                }
            }
        }

        this.setWorkingState(false);
    }

    public ItemContainerContents getInventoryContents() {
        List<ItemStack> items = new ArrayList<>(11 + UPGRADE_SLOTS);
        items.add(this.chargeContainer.getItem(0).copy());
        for (int i = 0; i < 9; i++) {
            items.add(this.inputContainer.getItem(i).copy());
        }
        items.add(this.outputContainer.getItem(0).copy());
        for (int i = 0; i < UPGRADE_SLOTS; i++) {
            items.add(this.upgradeContainer.getItem(i).copy());
        }
        return ItemContainerContents.fromItems(items);
    }

    public void loadInventoryContents(ItemContainerContents contents) {
        List<ItemStack> items = contents.itemCopies().toList();
        this.chargeContainer.setItem(0, items.size() > 0 ? items.get(0).copy() : ItemStack.EMPTY);
        for (int i = 0; i < 9; i++) {
            int idx = 1 + i;
            this.inputContainer.setItem(i, items.size() > idx ? items.get(idx).copy() : ItemStack.EMPTY);
        }
        this.outputContainer.setItem(0, items.size() > 10 ? items.get(10).copy() : ItemStack.EMPTY);
        for (int i = 0; i < UPGRADE_SLOTS; i++) {
            int idx = 11 + i;
            this.upgradeContainer.setItem(i, items.size() > idx ? items.get(idx).copy() : ItemStack.EMPTY);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.setStoredEnergy(components.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0));
        this.loadInventoryContents(components.getOrDefault(ModDataComponents.FABRICATOR_INVENTORY.get(), ItemContainerContents.EMPTY));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        int energy = this.energyStorage.getAmountAsInt();
        if (energy > 0) {
            components.set(ModDataComponents.STORED_ENERGY.get(), energy);
        }
        ItemContainerContents contents = getInventoryContents();
        if (!contents.equals(ItemContainerContents.EMPTY)) {
            components.set(ModDataComponents.FABRICATOR_INVENTORY.get(), contents);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stored_energy", this.energyStorage.getAmountAsInt());
        output.store("fabricator_inventory", ItemContainerContents.CODEC, getInventoryContents());
        output.putBoolean("is_crafting", this.isCrafting);
        output.putInt("process_progress", this.processProgress);
        output.putInt("current_max_process", this.currentMaxProcess);
        output.putBoolean("auto_craft", this.autoCraft);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read("fabricator_inventory", ItemContainerContents.CODEC).ifPresent(this::loadInventoryContents);
        this.energyStorage.set(Math.clamp(input.getIntOr("stored_energy", 0), 0, getEnergyCapacity()));
        this.isCrafting = input.getBooleanOr("is_crafting", false);
        this.processProgress = input.getIntOr("process_progress", 0);
        this.currentMaxProcess = input.getIntOr("current_max_process", FabricatorRecipe.DEFAULT_CRAFTING_TIME);
        this.autoCraft = input.getBooleanOr("auto_craft", false);
    }

    //#region AutoCraft
    public boolean isAutoCraft() {
        return this.autoCraft;
    }

    public void setAutoCraft(boolean autoCraft) {
        if (this.autoCraft != autoCraft) {
            this.autoCraft = autoCraft;
            this.setChanged();
        }
    }
    //#endregion
}