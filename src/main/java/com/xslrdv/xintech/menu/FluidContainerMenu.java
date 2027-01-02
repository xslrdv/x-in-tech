package com.xslrdv.xintech.menu;

import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.registry.ModMenus;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public class FluidContainerMenu extends AbstractContainerMenu {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;

    private final Container container;
    private final ContainerData data;
    @Nullable
    private final FluidContainerBlockEntity blockEntity;

    // Client
    public FluidContainerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
            containerId,
            playerInventory,
            new SimpleContainer(2),
            new SimpleContainerData(3),
            null
        );
    }

    // Server
    public FluidContainerMenu(
        int containerId,
        Inventory playerInventory,
        Container container,
        ContainerData data,
        @Nullable FluidContainerBlockEntity blockEntity
    ) {
        super(ModMenus.FLUID_CONTAINER.get(), containerId);
        checkContainerSize(container, 2);
        checkContainerDataCount(data, 3);
        this.container = container;
        this.data = data;
        this.blockEntity = blockEntity;

        this.addSlot(new Slot(container, INPUT_SLOT, 49, 30, Slot.Section.CONTAINER) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return 1;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return FluidContainerBlockEntity.canInsertIntoInputSlot(stack);
            }
        });

        this.addSlot(new Slot(container, OUTPUT_SLOT, 111, 30, Slot.Section.CONTAINER) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return 1;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return FluidContainerBlockEntity.canInsertIntoOutputSlot(stack);
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(data);
    }

    public int getFluidAmount() {
        return this.data.get(0);
    }

    public int getFluidCapacity() {
        return this.data.get(1) > 0 ? this.data.get(1) : FluidContainerBlockEntity.CAPACITY;
    }

    public FluidStack getFluid() {
        if (this.blockEntity != null) {
            return this.blockEntity.getFluid();
        }
        int fluidId = this.data.get(2);
        int amount = this.data.get(0);
        if (fluidId >= 0 && amount > 0) {
            return new FluidStack(BuiltInRegistries.FLUID.byId(fluidId), amount);
        }
        return FluidStack.EMPTY;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();

        if (index == INPUT_SLOT || index == OUTPUT_SLOT) {
            if (!moveItemStackTo(sourceStack, 2, 38, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (this.slots.get(INPUT_SLOT).mayPlace(sourceStack) && !this.slots.get(INPUT_SLOT).hasItem()) {
                ItemStack single = sourceStack.copyWithCount(1);
                this.slots.get(INPUT_SLOT).set(single);
                sourceStack.shrink(1);
            } else if (this.slots.get(OUTPUT_SLOT).mayPlace(sourceStack) && !this.slots.get(OUTPUT_SLOT).hasItem()) {
                ItemStack single = sourceStack.copyWithCount(1);
                this.slots.get(OUTPUT_SLOT).set(single);
                sourceStack.shrink(1);
            } else {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }

        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 74 + i * 18, Slot.Section.INVENTORY));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 132, Slot.Section.HOTBAR));
        }
    }
}
