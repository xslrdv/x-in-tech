package com.xslrdv.xintech.menu;

import com.xslrdv.xintech.block.entity.FurnaceGeneratorBlockEntity;
import com.xslrdv.xintech.registry.ModMenus;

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

public class FurnaceGeneratorMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    // Client
    public FurnaceGeneratorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(2), new SimpleContainerData(7));
    }

    // Server
    public FurnaceGeneratorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.FURNACE_GENERATOR.get(), containerId);
        checkContainerSize(container, 2);
        checkContainerDataCount(data, 7);
        this.container = container;
        this.data = data;

        this.addSlot(new Slot(container, FurnaceGeneratorBlockEntity.FUEL_SLOT, 80, 25, Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return FurnaceGeneratorBlockEntity.isFuelValid(stack);
            }
        });

        this.addSlot(new Slot(container, FurnaceGeneratorBlockEntity.CHARGE_SLOT, 142, 35, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return FurnaceGeneratorBlockEntity.canChargeItem(stack);
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(data);
    }

    public int getEnergyAmount() {
        return (this.data.get(0) & 0xFFFF) | (this.data.get(1) << 16);
    }

    public int getEnergyCapacity() {
        return (this.data.get(2) & 0xFFFF) | (this.data.get(3) << 16);
    }

    public int getBurnTime() {
        return this.data.get(4);
    }

    public int getMaxBurnTime() {
        return this.data.get(5);
    }

    public int getCurrentGeneration() {
        return this.data.get(6);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (index < 2) {
            if (!moveItemStackTo(sourceStack, 2, 38, true)) return ItemStack.EMPTY;
        } else if (FurnaceGeneratorBlockEntity.isFuelValid(sourceStack)) {
            if (!moveItemStackTo(sourceStack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (FurnaceGeneratorBlockEntity.canChargeItem(sourceStack)) {
            if (!moveItemStackTo(sourceStack, 1, 2, false)) return ItemStack.EMPTY;
        } else if (index < 29) {
            if (!moveItemStackTo(sourceStack, 29, 38, false)) return ItemStack.EMPTY;
        } else if (index < 38) {
            if (!moveItemStackTo(sourceStack, 2, 29, false)) return ItemStack.EMPTY;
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
        return this.container.stillValid(player);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18, Slot.Section.INVENTORY));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142, Slot.Section.HOTBAR));
        }
    }
}
