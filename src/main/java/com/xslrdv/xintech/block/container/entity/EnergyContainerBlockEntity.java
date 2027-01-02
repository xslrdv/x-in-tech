package com.xslrdv.xintech.block.container.entity;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.EnergyContainerMenu;
import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public class EnergyContainerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int CAPACITY = 30_000;
    public static final int TRANSFER_RATE = 50; // FE/t
    public static final int INPUT_SLOT = EnergyContainerMenu.INPUT_SLOT;
    public static final int OUTPUT_SLOT = EnergyContainerMenu.OUTPUT_SLOT;

    private final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(CAPACITY, TRANSFER_RATE, TRANSFER_RATE) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };

    private final SimpleContainer slots = new SimpleContainer(2) {
        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean canPlaceItem(int index, ItemStack stack) {
            if (index == INPUT_SLOT) {
                return canInsertIntoInputSlot(stack);
            }
            if (index == OUTPUT_SLOT) {
                return canInsertIntoOutputSlot(stack);
            }
            return false;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            EnergyContainerBlockEntity.this.setChanged();
        }
    };

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getAmountAsInt();
                case 1 -> CAPACITY;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // server sync
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public EnergyContainerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_CONTAINER.get(), pos, state);
    }

    public SimpleEnergyHandler getEnergyStorage() {
        return this.energyStorage;
    }

    public SimpleContainer getSlots() {
        return this.slots;
    }

    public ContainerData getData() {
        return this.data;
    }

    @Nullable
    public EnergyHandler getEnergyHandlerForSide(@Nullable Direction side) {
        return this.energyStorage;
    }

    public int getEnergy() {
        return this.energyStorage.getAmountAsInt();
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        // Левый слот (+): забираем из предмета и заряжаем контейнер
        ItemStack inStack = this.slots.getItem(INPUT_SLOT);
        if (!inStack.isEmpty() && this.energyStorage.getAmountAsInt() < CAPACITY) {
            ItemStack inCopy = inStack.copyWithCount(1);
            EnergyHandler itemHandler = inCopy.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(inCopy));
            if (itemHandler != null) {
                try (Transaction tx = Transaction.openRoot()) {
                    int extracted = itemHandler.extract(TRANSFER_RATE, tx);
                    if (extracted > 0) {
                        int inserted = this.energyStorage.insert(extracted, tx);
                        if (inserted > 0) {
                            if (inserted < extracted) {
                                try (Transaction exactTx = Transaction.openRoot()) {
                                    int ex2 = itemHandler.extract(inserted, exactTx);
                                    int in2 = this.energyStorage.insert(ex2, exactTx);
                                    if (in2 == ex2 && ex2 > 0) {
                                        exactTx.commit();
                                        this.slots.setItem(INPUT_SLOT, inCopy);
                                    }
                                }
                            } else {
                                tx.commit();
                                this.slots.setItem(INPUT_SLOT, inCopy);
                            }
                        }
                    }
                }
            }
        }

        // Правый слот (-): забираем из контейнера и заряжаем предмет
        ItemStack outStack = this.slots.getItem(OUTPUT_SLOT);
        if (!outStack.isEmpty() && this.energyStorage.getAmountAsInt() > 0) {
            ItemStack outCopy = outStack.copyWithCount(1);
            EnergyHandler itemHandler = outCopy.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(outCopy));
            if (itemHandler != null) {
                try (Transaction tx = Transaction.openRoot()) {
                    int extracted = this.energyStorage.extract(TRANSFER_RATE, tx);
                    if (extracted > 0) {
                        int inserted = itemHandler.insert(extracted, tx);
                        if (inserted > 0) {
                            if (inserted < extracted) {
                                try (Transaction exactTx = Transaction.openRoot()) {
                                    int ex2 = this.energyStorage.extract(inserted, exactTx);
                                    int in2 = itemHandler.insert(ex2, exactTx);
                                    if (in2 == ex2 && ex2 > 0) {
                                        exactTx.commit();
                                        this.slots.setItem(OUTPUT_SLOT, outCopy);
                                    }
                                }
                            } else {
                                tx.commit();
                                this.slots.setItem(OUTPUT_SLOT, outCopy);
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean canInsertIntoInputSlot(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        EnergyHandler handler = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
        if (handler == null) {
            return false;
        }
        try (Transaction tx = Transaction.openRoot()) {
            return handler.extract(TRANSFER_RATE, tx) > 0;
        }
    }

    public static boolean canInsertIntoOutputSlot(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        EnergyHandler handler = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
        if (handler == null) {
            return false;
        }
        try (Transaction tx = Transaction.openRoot()) {
            return handler.insert(TRANSFER_RATE, tx) > 0;
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block." + XInTech.MODID + ".energy_container");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new EnergyContainerMenu(containerId, playerInventory, this.slots, this.data, this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        syncToClient();
    }

    public void syncToClient() {
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("stored_energy", getEnergy());
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void setEnergySafe(int amount) {
        int clamped = Math.max(0, Math.min(amount, CAPACITY));
        this.energyStorage.set(clamped);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        int stored = components.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0);
        setEnergySafe(stored);
        setChanged();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        int energy = getEnergy();
        if (energy > 0) {
            components.set(ModDataComponents.STORED_ENERGY.get(), energy);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stored_energy", getEnergy());

        ItemStack inStack = this.slots.getItem(INPUT_SLOT);
        if (!inStack.isEmpty()) {
            output.store("input_slot", ItemStack.CODEC, inStack);
        }

        ItemStack outStack = this.slots.getItem(OUTPUT_SLOT);
        if (!outStack.isEmpty()) {
            output.store("output_slot", ItemStack.CODEC, outStack);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        setEnergySafe(input.getIntOr("stored_energy", 0));

        ItemStack inStack = input.read("input_slot", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        ItemStack outStack = input.read("output_slot", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.slots.setItem(INPUT_SLOT, inStack);
        this.slots.setItem(OUTPUT_SLOT, outStack);
    }
}
