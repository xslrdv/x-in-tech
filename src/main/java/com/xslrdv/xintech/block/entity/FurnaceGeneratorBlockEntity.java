package com.xslrdv.xintech.block.entity;

import com.xslrdv.xintech.block.FurnaceGeneratorBlock;
import com.xslrdv.xintech.datamap.FurnaceGeneratorFuelData;
import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.registry.ModDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FurnaceGeneratorBlockEntity extends BlockEntity implements WorldlyContainer {
    public static final int FUEL_SLOT = 0;
    public static final int CHARGE_SLOT = 1;
    public static final int CONTAINER_SIZE = 2;

    public static final int CAPACITY = 10_000;
    public static final int MAX_OUTPUT = 50; // FE per operation

    private static final int[] ALL_SLOTS = new int[]{FUEL_SLOT, CHARGE_SLOT};
    private static final int[] NO_SLOTS = new int[0];

    private int burnTime = 0;
    private int maxBurnTime = 0;
    private int currentGeneration = 0;

    private final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(CAPACITY, 0, MAX_OUTPUT) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            FurnaceGeneratorBlockEntity.this.setChanged();
        }
    };

    private final SimpleContainer inventory = new SimpleContainer(CONTAINER_SIZE) {
        @Override
        public void setChanged() {
            super.setChanged();
            FurnaceGeneratorBlockEntity.this.setChanged();
        }
    };

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int energy = energyStorage.getAmountAsInt();
            return switch (index) {
                case 0 -> energy & 0xFFFF;
                case 1 -> (energy >>> 16) & 0xFFFF;
                case 2 -> CAPACITY & 0xFFFF;
                case 3 -> (CAPACITY >>> 16) & 0xFFFF;
                case 4 -> burnTime;
                case 5 -> maxBurnTime;
                case 6 -> currentGeneration;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 7;
        }
    };

    public FurnaceGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FURNACE_GENERATOR.get(), pos, state);
    }

    public EnergyHandler getEnergyStorage() {
        return this.energyStorage;
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public int getStoredEnergy() {
        return this.energyStorage.getAmountAsInt();
    }

    public int getEnergyCapacity() {
        return CAPACITY;
    }

    public void setStoredEnergy(int energy) {
        int clamped = Math.clamp(energy, 0, CAPACITY);
        if (this.energyStorage.getAmountAsInt() != clamped) {
            this.energyStorage.set(clamped);
            this.setChanged();
        }
    }

    public int getBurnTime() {
        return this.burnTime;
    }

    public int getMaxBurnTime() {
        return this.maxBurnTime;
    }

    public int getCurrentGeneration() {
        return this.currentGeneration;
    }

    public ContainerData getData() {
        return this.data;
    }

    @Nullable
    public EnergyHandler getEnergyHandlerForSide(@Nullable Direction side) {
        return isEnergyOutputSide(side) ? this.energyStorage : null;
    }

    private final ResourceHandler<ItemResource> itemCapHandler = new ResourceHandler<>() {
        private final ResourceHandler<ItemResource> delegate = VanillaContainerWrapper.of(FurnaceGeneratorBlockEntity.this.inventory);

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public ItemResource getResource(int index) {
            return delegate.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            return delegate.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return delegate.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            if (!delegate.isValid(index, resource)) return false;
            ItemStack stack = resource.toStack();
            if (index == FUEL_SLOT) return isFuelValid(stack);
            if (index == CHARGE_SLOT) return canChargeItem(stack);
            return false;
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            if (index != FUEL_SLOT && index != CHARGE_SLOT) return 0;
            if (!isValid(index, resource)) return 0;
            return delegate.insert(index, resource, amount, transaction);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };

    @Nullable
    public ResourceHandler<ItemResource> getItemCapHandler(@Nullable Direction side) {
        return isFront(side) ? this.itemCapHandler : null;
    }

    private boolean isFront(@Nullable Direction side) {
        if (side == null) return true;
        if (side == Direction.UP) return false;
        Direction facing = this.getBlockState().getValue(FurnaceGeneratorBlock.FACING);
        return side == facing;
    }

    private boolean isEnergyOutputSide(@Nullable Direction side) {
        if (side == null) return true;
        if (side == Direction.UP) return false;
        Direction facing = this.getBlockState().getValue(FurnaceGeneratorBlock.FACING);
        return side != facing;
    }

    //#region Fuel Control
    public static boolean isFuelValid(ItemStack stack) {
        return getFuelData(stack) != null;
    }

    @Nullable
    public static FurnaceGeneratorFuelData getFuelData(ItemStack stack) {
        if (stack.isEmpty()) return null;
        return stack.typeHolder().getData(ModDataMaps.FURNACE_GENERATOR_FUEL);
    }
    //#endregion

    //#region Tick
    public static void serverTick(Level level, BlockPos pos, BlockState state, FurnaceGeneratorBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }

        boolean dirty = false;
        boolean wasLit = be.burnTime > 0;
        int currentEnergy = be.getStoredEnergy();

        if (be.burnTime > 0) {
            be.burnTime--;
            if (be.currentGeneration > 0 && currentEnergy < CAPACITY) {
                be.setStoredEnergy(currentEnergy + be.currentGeneration);
            }
            dirty = true;
        }

        if (be.burnTime <= 0 && be.getStoredEnergy() < CAPACITY) {
            ItemStack fuelStack = be.inventory.getItem(FUEL_SLOT);
            FurnaceGeneratorFuelData fuelData = getFuelData(fuelStack);

            if (fuelData != null) {
                be.burnTime = fuelData.burnTime();
                be.maxBurnTime = fuelData.burnTime();
                be.currentGeneration = fuelData.energyPerTick();

                fuelStack.shrink(1);
                be.inventory.setItem(FUEL_SLOT, fuelStack.isEmpty() ? ItemStack.EMPTY : fuelStack);
                be.inventory.setChanged();
                dirty = true;
            } else if (be.maxBurnTime != 0 || be.currentGeneration != 0) {
                be.maxBurnTime = 0;
                be.currentGeneration = 0;
                dirty = true;
            }
        } else if (be.burnTime <= 0 && (be.maxBurnTime != 0 || be.currentGeneration != 0)) {
            be.maxBurnTime = 0;
            be.currentGeneration = 0;
            dirty = true;
        }

        boolean isLit = be.burnTime > 0;
        if (wasLit != isLit && state.hasProperty(FurnaceGeneratorBlock.LIT) && state.getValue(FurnaceGeneratorBlock.LIT) != isLit) {
            level.setBlock(pos, state.setValue(FurnaceGeneratorBlock.LIT, isLit), Block.UPDATE_ALL);
            dirty = true;
        }

        be.chargeItemInSlot();
        be.pushEnergyToFront();

        if (dirty) {
            be.setChanged();
        }
    }

    private void chargeItemInSlot() {
        ItemStack stack = this.inventory.getItem(CHARGE_SLOT);
        int currentEnergy = getStoredEnergy();
        if (stack.isEmpty() || currentEnergy <= 0) return;

        ItemAccess slotAccess = ItemAccess.forHandlerIndex(
            VanillaContainerWrapper.of(this.inventory), CHARGE_SLOT
        );
        EnergyHandler itemEnergy = slotAccess.getCapability(Capabilities.Energy.ITEM);
        if (itemEnergy == null) return;

        int available = Math.min(currentEnergy, MAX_OUTPUT);
        if (available <= 0) return;

        int accepted;
        try (Transaction sim = Transaction.openRoot()) {
            accepted = itemEnergy.insert(available, sim);
        }

        if (accepted > 0) {
            try (Transaction tx = Transaction.openRoot()) {
                int inserted = itemEnergy.insert(accepted, tx);
                if (inserted > 0) {
                    tx.commit();
                    setStoredEnergy(getStoredEnergy() - inserted);
                }
            }
        }
    }

    public static boolean canChargeItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        SimpleContainer temp = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(temp), 0);
        EnergyHandler handler = access.getCapability(Capabilities.Energy.ITEM);
        return handler != null && handler.getCapacityAsInt() > 0;
    }

    private void pushEnergyToFront() {
        if (this.level == null) return;

        int currentEnergy = getStoredEnergy();
        if (currentEnergy <= 0) return;

        Direction facing = this.getBlockState().getValue(FurnaceGeneratorBlock.FACING);
        BlockPos targetPos = this.worldPosition.relative(facing);

        EnergyHandler targetEnergy = this.level.getCapability(
            Capabilities.Energy.BLOCK,
            targetPos,
            facing.getOpposite()
        );
        if (targetEnergy == null) return;

        int available = Math.min(currentEnergy, MAX_OUTPUT);
        if (available <= 0) return;

        int accepted;
        try (Transaction sim = Transaction.openRoot()) {
            accepted = targetEnergy.insert(available, sim);
        }

        if (accepted > 0) {
            try (Transaction tx = Transaction.openRoot()) {
                int inserted = targetEnergy.insert(accepted, tx);
                if (inserted > 0) {
                    tx.commit();
                    setStoredEnergy(getStoredEnergy() - inserted);
                }
            }
        }
    }
    //#endregion

    //#region WorldlyContainer
    @Override
    public int[] getSlotsForFace(Direction side) {
        return isFront(side) ? ALL_SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        if (!isFront(direction)) return false;
        if (index == FUEL_SLOT) return isFuelValid(stack);
        if (index == CHARGE_SLOT) return canChargeItem(stack);
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return this.inventory.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.inventory.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return this.inventory.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return this.inventory.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.inventory.setItem(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return net.minecraft.world.Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.inventory.clearContent();
    }
    //#endregion

    //#region Save, Load and Data Components
    public ItemContainerContents getInventoryContents() {
        return ItemContainerContents.fromItems(List.of(
            this.inventory.getItem(FUEL_SLOT).copy(),
            this.inventory.getItem(CHARGE_SLOT).copy()
        ));
    }

    public void loadInventoryContents(ItemContainerContents contents) {
        List<ItemStack> items = contents.itemCopies().toList();
        this.inventory.setItem(FUEL_SLOT, items.size() > 0 ? items.get(0).copy() : ItemStack.EMPTY);
        this.inventory.setItem(CHARGE_SLOT, items.size() > 1 ? items.get(1).copy() : ItemStack.EMPTY);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.setStoredEnergy(components.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0));
        this.loadInventoryContents(components.getOrDefault(ModDataComponents.FURNACE_GENERATOR_INVENTORY.get(), ItemContainerContents.EMPTY));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        ItemContainerContents contents = getInventoryContents();
        if (!contents.equals(ItemContainerContents.EMPTY)) {
            components.set(ModDataComponents.FURNACE_GENERATOR_INVENTORY.get(), contents);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stored_energy", this.energyStorage.getAmountAsInt());
        output.store("furnace_generator_inventory", ItemContainerContents.CODEC, getInventoryContents());
        output.putInt("burn_time", this.burnTime);
        output.putInt("max_burn_time", this.maxBurnTime);
        output.putInt("current_generation", this.currentGeneration);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read("furnace_generator_inventory", ItemContainerContents.CODEC).ifPresent(this::loadInventoryContents);
        this.energyStorage.set(Math.clamp(input.getIntOr("stored_energy", 0), 0, CAPACITY));
        this.burnTime = input.getIntOr("burn_time", 0);
        this.maxBurnTime = input.getIntOr("max_burn_time", 0);
        this.currentGeneration = input.getIntOr("current_generation", 0);
    }
    //#endregion
}
