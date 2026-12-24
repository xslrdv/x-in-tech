package com.xslrdv.xintech.menu;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import com.xslrdv.xintech.item.ModuleItem;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.registry.ModMenus;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

public class ModificationMenu extends AbstractContainerMenu {

    // Install slot coords
    public static final int INSTALL_SLOT_X = 8;
    public static final int INSTALL_SLOT_Y = 54;

    // Slot indices
    public static final int INSTALL_SLOT_INDEX = 0;
    private static final int CONTAINER_SLOTS = 1;

    // 3 seconds (20 ticks/sec * 3)
    public static final int INSTALL_DURATION = 60;
    public static final int TOGGLE_MODULE_BUTTON_OFFSET = 1000;

    private static final Set<Supplier<? extends Item>> MODIFIABLE_ITEMS = Set.of(
        ModItems.DISINTEGRATOR
    );

    private final Player player;
    private final int lockedSlotIndex; // Index inside player.getInventory() (0..8 for hotbar)
    private final Container installContainer;
    private final ContainerData data;

    private int installProgress = 0;
    private int syncedEnergy = 0;
    private int syncedCapacity = 0;
    private int syncedInstallProgress = 0;
    private long lastTickTime = -1;

    // Client
    public ModificationMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, playerInventory.getSelectedSlot());
    }

    // Server
    public ModificationMenu(int containerId, Inventory playerInventory, int lockedSlotIndex) {
        super(ModMenus.MODIFICATION.get(), containerId);
        this.player = playerInventory.player;
        this.lockedSlotIndex = lockedSlotIndex;
        this.installContainer = new SimpleContainer(1) {
            @Override
            public void setChanged() {
                super.setChanged();
                ModificationMenu.this.slotsChanged(this);
            }
        };

        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                boolean client = player.level().isClientSide();
                int energy = client ? syncedEnergy : readEnergy();
                int capacity = client ? syncedCapacity : readMaxEnergy();
                int progress = client ? syncedInstallProgress : installProgress;

                return switch (index) {
                    case 0 -> energy & 0xFFFF;
                    case 1 -> (energy >>> 16) & 0xFFFF;
                    case 2 -> capacity & 0xFFFF;
                    case 3 -> (capacity >>> 16) & 0xFFFF;
                    case 4 -> progress;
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
                    case 4 -> syncedInstallProgress = value;
                }
            }

            @Override
            public int getCount() {
                return 5;
            }
        };

        // Install modification slot
        this.addSlot(new Slot(this.installContainer, 0, INSTALL_SLOT_X, INSTALL_SLOT_Y, Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                ItemStack target = getTargetItem();
                return !target.isEmpty() && ModuleItem.canInstallOn(target, stack);
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(this.data);
    }

    public static boolean isModifiableItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (Supplier<? extends Item> supplier : MODIFIABLE_ITEMS) {
            if (stack.is(supplier.get())) {
                return true;
            }
        }
        return false;
    }

    public ItemStack getTargetItem() {
        if (this.lockedSlotIndex < 0 || this.lockedSlotIndex >= this.player.getInventory().getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return this.player.getInventory().getItem(this.lockedSlotIndex);
    }

    @Override
    public void broadcastChanges() {
        if (!this.player.level().isClientSide()) {
            tickInstallModule();
        }
        super.broadcastChanges();
    }

    private void tickInstallModule() {
        long gameTime = this.player.level().getGameTime();
        if (gameTime == this.lastTickTime) {
            return;
        }
        this.lastTickTime = gameTime;

        ItemStack target = getTargetItem();
        ItemStack toInstall = this.installContainer.getItem(0);

        if (!canInstallCurrentModule(target, toInstall)) {
            this.installProgress = 0;
            return;
        }

        this.installProgress++;
        if (this.installProgress >= INSTALL_DURATION) {
            if (ModuleItem.tryInstallOne(target, toInstall)) {
                ItemStack remaining = toInstall.copy();
                remaining.shrink(1);
                this.installContainer.setItem(0, remaining.isEmpty() ? ItemStack.EMPTY : remaining);
                this.player.getInventory().setChanged();
            }
            this.installProgress = 0;
        }
    }

    private boolean canInstallCurrentModule(ItemStack target, ItemStack toInstall) {
        if (target.isEmpty() || toInstall.isEmpty()) return false;
        if (!ModuleItem.canInstallOn(target, toInstall)) return false;

        int max = ModuleItem.getMaxCount(toInstall);
        if (max <= 0) return false;

        return ModuleItem.getInstalledCount(target, toInstall.getItem()) < max;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!player.level().isClientSide()) {
            ItemStack target = getTargetItem();
            if (target.isEmpty()) return false;

            List<ItemStack> modules = ModuleItem.getModules(target);

            // Shift + click: Enable/Disable module
            if (buttonId >= TOGGLE_MODULE_BUTTON_OFFSET) {
                int index = buttonId - TOGGLE_MODULE_BUTTON_OFFSET;
                if (index < 0 || index >= modules.size()) return false;

                Item moduleItem = modules.get(index).getItem();
                ModuleItem.toggleModule(target, moduleItem);

                player.getInventory().setChanged();
                this.broadcastChanges();
                return true;
            }

            // Ctrl + click: remove 1 module straight into player inventory
            if (buttonId < 0 || buttonId >= modules.size()) return false;

            ItemStack candidate = modules.get(buttonId);
            Item removedItem = candidate.getItem();
            int prevCount = candidate.getCount();

            ItemStack removed = ModuleItem.removeOne(target, buttonId);
            if (!removed.isEmpty()) {
                if (prevCount <= 1) {
                    ModuleItem.setModuleEnabled(target, removedItem, true);
                }

                if (!player.getInventory().add(removed)) {
                    if (player instanceof ServerPlayer sp) {
                        sp.drop(removed, false, Prediction.SERVER_ONLY);
                    }
                }

                player.getInventory().setChanged();
                this.broadcastChanges();
                return true;
            }
        }
        return super.clickMenuButton(player, buttonId);
    }

    private int readEnergy() {
        ItemStack target = getTargetItem();
        if (target.isEmpty()) return 0;
        EnergyHandler handler = target.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(target));
        return handler != null ? handler.getAmountAsInt() : 0;
    }

    private int readMaxEnergy() {
        ItemStack target = getTargetItem();
        if (target.isEmpty()) return 0;
        EnergyHandler handler = target.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(target));
        return handler != null ? (int) Math.min(Integer.MAX_VALUE, handler.getCapacityAsLong()) : 0;
    }

    public int getEnergy() {
        return this.player.level().isClientSide() ? this.syncedEnergy : readEnergy();
    }

    public int getMaxEnergy() {
        return this.player.level().isClientSide() ? this.syncedCapacity : readMaxEnergy();
    }

    public int getEnergyScaled(int pixels) {
        int max = getMaxEnergy();
        int energy = getEnergy();
        if (max <= 0 || energy <= 0) return 0;
        return Math.min(pixels, Math.round((float) energy * pixels / (float) max));
    }

    public int getInstallProgress() {
        return this.player.level().isClientSide() ? this.syncedInstallProgress : this.installProgress;
    }

    public int getInstallProgressScaled(int pixels) {
        int progress = getInstallProgress();
        if (progress <= 0 || progress >= INSTALL_DURATION) return 0;
        return Math.min(pixels, Math.round((float) progress * pixels / (float) INSTALL_DURATION));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        // Return any item left in the install slot back to the player
        if (!player.level().isClientSide()) {
            this.clearContainer(player, this.installContainer);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;

        // Prevent moving the locked target item
        if (!sourceSlot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();

        if (index < CONTAINER_SLOTS) {
            if (!moveItemStackTo(sourceStack, CONTAINER_SLOTS, CONTAINER_SLOTS + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            ItemStack target = getTargetItem();
            if (!target.isEmpty()
                    && ModuleItem.canInstallOn(target, sourceStack)
                    && moveItemStackTo(sourceStack, INSTALL_SLOT_INDEX, INSTALL_SLOT_INDEX + 1, false)) {
                // moved full stack to install slot
            } else if (index < CONTAINER_SLOTS + 27) {
                if (!moveItemStackTo(sourceStack, CONTAINER_SLOTS + 27, CONTAINER_SLOTS + 36, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < CONTAINER_SLOTS + 36) {
                if (!moveItemStackTo(sourceStack, CONTAINER_SLOTS, CONTAINER_SLOTS + 27, false)) {
                    return ItemStack.EMPTY;
                }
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
        ItemStack target = getTargetItem();
        return !target.isEmpty() && isModifiableItem(target);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                int slotIndex = l + i * 9 + 9;
                this.addSlot(createPlayerSlot(playerInventory, slotIndex, 8 + l * 18, 85 + i * 18, Slot.Section.INVENTORY));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(createPlayerSlot(playerInventory, i, 8 + i * 18, 143, Slot.Section.HOTBAR));
        }
    }

    private Slot createPlayerSlot(Inventory inv, int invSlotIndex, int x, int y, Slot.Section section) {
        return new Slot(inv, invSlotIndex, x, y, section) {
            @Override
            public boolean mayPickup(Player player) {
                return invSlotIndex != lockedSlotIndex;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return invSlotIndex != lockedSlotIndex;
            }
        };
    }

    public boolean isInstalling() {
        if (this.player.level().isClientSide()) {
            ItemStack target = getTargetItem();
            ItemStack toInstall = this.installContainer.getItem(0);
            return this.syncedInstallProgress > 0 && canInstallCurrentModule(target, toInstall);
        }
        return this.installProgress > 0;
    }
}
