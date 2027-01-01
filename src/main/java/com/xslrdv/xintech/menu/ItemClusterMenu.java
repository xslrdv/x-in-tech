package com.xslrdv.xintech.menu;

import com.xslrdv.xintech.registry.ModMenus;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ItemClusterMenu extends AbstractContainerMenu {
    public static final int CLUSTER_SLOT = 0;
    public static final int BUTTON_TAKE_STACK = 0;
    public static final int BUTTON_TAKE_ONE = 1;

    private final Container container;
    private final ContainerData data;

    // Client
    public ItemClusterMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(1), new SimpleContainerData(2));
    }

    // Server
    public ItemClusterMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.ITEM_CLUSTER.get(), containerId);
        checkContainerSize(container, 1);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;

        this.addSlot(new Slot(container, CLUSTER_SLOT, 80, 30, Slot.Section.CONTAINER) {
            @Override
            public ItemStack getItem() {
                ItemStack stack = super.getItem();
                if (!stack.isEmpty()) {
                    return stack.copyWithCount(1);
                }
                return stack;
            }

            @Override
            public int getMaxStackSize() {
                return ItemClusterMenu.this.getMaxCount();
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return ItemClusterMenu.this.getMaxCount();
            }
        });


        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(data);
    }

    public int getStoredCount() {
        return this.data.get(0);
    }

    public int getMaxCount() {
        return this.data.get(1);
    }

    public int getItemMaxStackSize() {
        ItemStack stack = this.slots.get(CLUSTER_SLOT).getItem();
        return stack.isEmpty() ? 64 : stack.getMaxStackSize();
    }

    private void returnToCluster(ItemStack remainder) {
        if (remainder.isEmpty()) {
            return;
        }
        ItemStack after = this.container.getItem(CLUSTER_SLOT);
        if (after.isEmpty()) {
            this.container.setItem(CLUSTER_SLOT, remainder);
        } else {
            this.container.setItem(CLUSTER_SLOT, after.copyWithCount(after.getCount() + remainder.getCount()));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player.level().isClientSide()) {
            return false;
        }

        ItemStack preview = this.container.getItem(CLUSTER_SLOT);
        if (preview.isEmpty()) {
            return false;
        }

        int amount = switch (id) {
            case BUTTON_TAKE_STACK -> preview.getMaxStackSize();
            case BUTTON_TAKE_ONE -> 1;
            default -> 0;
        };

        if (amount <= 0) {
            return false;
        }

        ItemStack extracted = this.container.removeItem(CLUSTER_SLOT, amount);
        if (extracted.isEmpty()) {
            return false;
        }

        player.getInventory().add(extracted);
        if (!extracted.isEmpty()) {
            returnToCluster(extracted);
        }

        this.broadcastChanges();
        return true;
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (slotId == CLUSTER_SLOT && input == ContainerInput.PICKUP) {
            ItemStack carried = this.getCarried();

            if (carried.isEmpty()) {
                if (!player.level().isClientSide()) {
                    ItemStack preview = this.container.getItem(CLUSTER_SLOT);
                    if (!preview.isEmpty()) {
                        int maxTake = preview.getMaxStackSize();
                        int amount = (button == 1) ? Math.max(1, maxTake / 2) : maxTake;
                        ItemStack extracted = this.container.removeItem(CLUSTER_SLOT, amount);
                        if (!extracted.isEmpty()) {
                            this.setCarried(extracted);
                        }
                        this.broadcastChanges();
                    }
                }
                return;
            }

            if (this.container.canPlaceItem(CLUSTER_SLOT, carried)) {
                int space = getMaxCount() - getStoredCount();
                if (space > 0) {
                    if (!player.level().isClientSide()) {
                        int toMove = (button == 1) ? 1 : carried.getCount();
                        toMove = Math.min(space, toMove);

                        ItemStack preview = this.container.getItem(CLUSTER_SLOT);
                        if (preview.isEmpty()) {
                            this.container.setItem(CLUSTER_SLOT, carried.copyWithCount(toMove));
                        } else {
                            this.container.setItem(CLUSTER_SLOT, preview.copyWithCount(preview.getCount() + toMove));
                        }

                        carried.shrink(toMove);
                        if (carried.isEmpty()) {
                            this.setCarried(ItemStack.EMPTY);
                        }
                        this.broadcastChanges();
                    }
                    return;
                }
            }

            return;
        }

        super.clicked(slotId, button, input, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        if (index == CLUSTER_SLOT) {
            if (player.level().isClientSide()) {
                return ItemStack.EMPTY;
            }

            ItemStack preview = this.container.getItem(CLUSTER_SLOT);
            if (preview.isEmpty()) {
                return ItemStack.EMPTY;
            }

            int maxTake = preview.getMaxStackSize();
            ItemStack extracted = this.container.removeItem(CLUSTER_SLOT, maxTake);
            if (extracted.isEmpty()) {
                return ItemStack.EMPTY;
            }

            ItemStack toInsert = extracted.copy();
            if (!moveItemStackTo(toInsert, 1, 37, true)) {
                returnToCluster(extracted);
                this.broadcastChanges();
                return ItemStack.EMPTY;
            }

            if (!toInsert.isEmpty()) {
                returnToCluster(toInsert);
            }

            this.broadcastChanges();
            return ItemStack.EMPTY;
        } else {
            if (player.level().isClientSide()) {
                return ItemStack.EMPTY;
            }

            ItemStack sourceStack = sourceSlot.getItem();
            if (!this.container.canPlaceItem(CLUSTER_SLOT, sourceStack)) {
                return ItemStack.EMPTY;
            }

            int space = getMaxCount() - getStoredCount();
            if (space <= 0) {
                return ItemStack.EMPTY;
            }

            int toMove = Math.min(space, sourceStack.getCount());
            if (toMove <= 0) {
                return ItemStack.EMPTY;
            }

            ItemStack preview = this.container.getItem(CLUSTER_SLOT);
            if (preview.isEmpty()) {
                this.container.setItem(CLUSTER_SLOT, sourceStack.copyWithCount(toMove));
            } else {
                this.container.setItem(CLUSTER_SLOT, preview.copyWithCount(preview.getCount() + toMove));
            }

            sourceStack.shrink(toMove);
            if (sourceStack.isEmpty()) {
                sourceSlot.set(ItemStack.EMPTY);
            } else {
                sourceSlot.setChanged();
            }

            this.broadcastChanges();
            return ItemStack.EMPTY;
        }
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
