package com.xslrdv.xintech.menu;

import com.xslrdv.xintech.registry.ModMenus;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ItemContainerMenu extends AbstractContainerMenu {
    public static final int ROWS = 7;
    public static final int COLS = 10;
    public static final int CONTAINER_SLOTS = ROWS * COLS;

    private final Container container;

    // Client
    public ItemContainerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(CONTAINER_SLOTS));
    }

    // Server
    public ItemContainerMenu(int containerId, Inventory playerInventory, Container container) {
        super(ModMenus.ITEM_CONTAINER.get(), containerId);
        checkContainerSize(container, CONTAINER_SLOTS);
        this.container = container;

        for (int row = 0; row < ROWS; ++row) {
            for (int col = 0; col < COLS; ++col) {
                this.addSlot(new Slot(container, col + row * COLS, 8 + col * 18, 18 + row * 18, Slot.Section.CONTAINER));
            }
        }

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        int invStart = CONTAINER_SLOTS;
        int hotbarStart = invStart + 27;
        int totalSlots = hotbarStart + 9;

        if (index < CONTAINER_SLOTS) {
            if (!moveItemStackTo(sourceStack, invStart, totalSlots, true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(sourceStack, 0, CONTAINER_SLOTS, false)) return ItemStack.EMPTY;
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
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 17 + l * 18, 158 + i * 18, Slot.Section.INVENTORY));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 17 + i * 18, 216, Slot.Section.HOTBAR));
        }
    }
}
