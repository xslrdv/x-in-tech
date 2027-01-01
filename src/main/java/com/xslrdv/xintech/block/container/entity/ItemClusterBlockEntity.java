package com.xslrdv.xintech.block.container.entity;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.ItemClusterMenu;
import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;

import org.jetbrains.annotations.Nullable;
import java.util.List;

public class ItemClusterBlockEntity extends BlockEntity implements MenuProvider {
    public static final int MAX_COUNT = 8096;

    private ItemStack storedTemplate = ItemStack.EMPTY;
    private int storedCount = 0;

    private final SimpleContainer container = new SimpleContainer(1) {
        @Override
        public ItemStack getItem(int index) {
            if (storedTemplate.isEmpty() || storedCount <= 0) {
                return ItemStack.EMPTY;
            }
            return storedTemplate.copyWithCount(Math.min(storedCount, storedTemplate.getMaxStackSize()));
        }

        @Override
        public ItemStack removeItem(int index, int count) {
            return extractItems(count);
        }

        @Override
        public ItemStack removeItemNoUpdate(int index) {
            return extractItems(storedTemplate.isEmpty() ? 0 : storedTemplate.getMaxStackSize());
        }

        @Override
        public void setItem(int index, ItemStack stack) {
            int maxStack = storedTemplate.isEmpty() ? 64 : storedTemplate.getMaxStackSize();
            int visibleBefore = storedTemplate.isEmpty() || storedCount <= 0
                ? 0
                : Math.min(storedCount, maxStack);

            if (stack.isEmpty()) {
                storedCount = Math.max(0, storedCount - visibleBefore);
                if (storedCount <= 0) {
                    storedCount = 0;
                    storedTemplate = ItemStack.EMPTY;
                }
            } else if (storedTemplate.isEmpty() || storedCount <= 0) {
                storedTemplate = stack.copyWithCount(1);
                storedCount = Math.min(stack.getCount(), MAX_COUNT);
            } else if (ItemStack.isSameItemSameComponents(storedTemplate, stack)) {
                int diff = stack.getCount() - visibleBefore;
                storedCount = Math.clamp(storedCount + diff, 0, MAX_COUNT);
                if (storedCount <= 0) {
                    storedTemplate = ItemStack.EMPTY;
                }
            }
            setChanged();
        }

        @Override
        public int getMaxStackSize() {
            return MAX_COUNT;
        }

        @Override
        public boolean canPlaceItem(int index, ItemStack stack) {
            return storedTemplate.isEmpty()
                || storedCount <= 0
                || (storedCount < MAX_COUNT && ItemStack.isSameItemSameComponents(storedTemplate, stack));
        }

        @Override
        public void setChanged() {
            super.setChanged();
            ItemClusterBlockEntity.this.setChanged();
        }
    };

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? storedCount : MAX_COUNT;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                storedCount = Math.clamp(value, 0, MAX_COUNT);
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    private record ClusterSnapshot(ItemStack template, int count) {}

    private final SnapshotJournal<ClusterSnapshot> journal = new SnapshotJournal<>() {
        @Override
        protected ClusterSnapshot createSnapshot() {
            return new ClusterSnapshot(storedTemplate.copy(), storedCount);
        }

        @Override
        protected void revertToSnapshot(ClusterSnapshot snapshot) {
            storedTemplate = snapshot.template();
            storedCount = snapshot.count();
        }

        @Override
        protected void onRootCommit(ClusterSnapshot originalState) {
            setChanged();
        }
    };


    private final ResourceHandler<ItemResource> itemHandler = new ResourceHandler<>() {
        @Override
        public int size() {
            return 1;
        }

        @Override
        public ItemResource getResource(int index) {
            if (index != 0 || storedTemplate.isEmpty() || storedCount <= 0) {
                return ItemResource.EMPTY;
            }
            return ItemResource.of(storedTemplate);
        }

        @Override
        public long getAmountAsLong(int index) {
            return index == 0 ? storedCount : 0;
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return index == 0 ? MAX_COUNT : 0;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            if (index != 0 || resource.isEmpty()) {
                return false;
            }
            return storedTemplate.isEmpty()
                || storedCount <= 0
                || resource.matches(storedTemplate);
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            if (!isValid(index, resource) || amount <= 0) {
                return 0;
            }
            int space = MAX_COUNT - storedCount;
            int toInsert = Math.min(space, amount);
            if (toInsert <= 0) {
                return 0;
            }

            journal.updateSnapshots(transaction);
            if (storedTemplate.isEmpty() || storedCount <= 0) {
                storedTemplate = resource.toStack(1);
            }
            storedCount += toInsert;
            return toInsert;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            if (index != 0 || storedTemplate.isEmpty() || storedCount <= 0 || amount <= 0) {
                return 0;
            }
            if (!resource.matches(storedTemplate)) {
                return 0;
            }
            int toExtract = Math.min(storedCount, amount);

            journal.updateSnapshots(transaction);
            storedCount -= toExtract;
            if (storedCount <= 0) {
                storedCount = 0;
                storedTemplate = ItemStack.EMPTY;
            }
            return toExtract;
        }
    };

    public ItemClusterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_CLUSTER.get(), pos, state);
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        return this.itemHandler;
    }

    public SimpleContainer getContainer() {
        return this.container;
    }

    public ContainerData getData() {
        return this.data;
    }

    public ItemStack getStoredTemplate() {
        return this.storedTemplate;
    }

    public int getStoredCount() {
        return this.storedCount;
    }

    public ItemStack insertItems(ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (!storedTemplate.isEmpty() && storedCount > 0 && !ItemStack.isSameItemSameComponents(storedTemplate, stack)) {
            return stack;
        }
        int space = MAX_COUNT - storedCount;
        if (space <= 0) {
            return stack;
        }
        int toInsert = Math.min(space, stack.getCount());
        if (!simulate) {
            if (storedTemplate.isEmpty() || storedCount <= 0) {
                storedTemplate = stack.copyWithCount(1);
            }
            storedCount += toInsert;
            setChanged();
        }
        if (toInsert == stack.getCount()) {
            return ItemStack.EMPTY;
        }
        ItemStack remainder = stack.copy();
        remainder.shrink(toInsert);
        return remainder;
    }

    public ItemStack extractItems(int amount) {
        if (storedTemplate.isEmpty() || storedCount <= 0 || amount <= 0) {
            return ItemStack.EMPTY;
        }
        int maxPull = Math.min(Math.min(amount, storedCount), storedTemplate.getMaxStackSize());
        ItemStack extracted = storedTemplate.copyWithCount(maxPull);
        storedCount -= maxPull;
        if (storedCount <= 0) {
            storedCount = 0;
            storedTemplate = ItemStack.EMPTY;
        }
        setChanged();
        return extracted;
    }

    public CustomData getStoredCustomData() {
        if (this.storedTemplate.isEmpty() || this.storedCount <= 0) {
            return CustomData.EMPTY;
        }
        CompoundTag tag = new CompoundTag();
        tag.putInt("stored_count", this.storedCount);
        tag.store("stored_item", ItemStack.CODEC, this.storedTemplate);
        return CustomData.of(tag);
    }

    public void loadStoredCustomData(CustomData customData) {
        if (customData == null || customData.isEmpty()) {
            this.storedCount = 0;
            this.storedTemplate = ItemStack.EMPTY;
            setChanged();
            return;
        }
        CompoundTag tag = customData.copyTag();
        this.storedCount = Math.clamp(tag.getIntOr("stored_count", 0), 0, MAX_COUNT);
        this.storedTemplate = tag.read("stored_item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (this.storedTemplate.isEmpty() || this.storedCount <= 0) {
            this.storedTemplate = ItemStack.EMPTY;
            this.storedCount = 0;
        }
        setChanged();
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
        tag.putInt("stored_count", this.storedCount);
        if (!this.storedTemplate.isEmpty()) {
            tag.store("stored_item", ItemStack.CODEC, this.storedTemplate);
        }
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        ItemContainerContents contents = components.getOrDefault(ModDataComponents.CLUSTER_ITEM.get(), ItemContainerContents.EMPTY);
        this.storedTemplate = contents.copyOne();
        this.storedCount = Math.clamp(components.getOrDefault(ModDataComponents.CLUSTER_COUNT.get(), 0), 0, MAX_COUNT);
        if (this.storedTemplate.isEmpty() || this.storedCount <= 0) {
            this.storedTemplate = ItemStack.EMPTY;
            this.storedCount = 0;
        }
        setChanged();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.storedTemplate.isEmpty() && this.storedCount > 0) {
            components.set(ModDataComponents.CLUSTER_ITEM.get(), ItemContainerContents.fromItems(List.of(this.storedTemplate.copyWithCount(1))));
            components.set(ModDataComponents.CLUSTER_COUNT.get(), this.storedCount);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block." + XInTech.MODID + ".item_cluster");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ItemClusterMenu(containerId, playerInventory, this.container, this.data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stored_count", this.storedCount);
        if (!this.storedTemplate.isEmpty()) {
            output.store("stored_item", ItemStack.CODEC, this.storedTemplate);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.storedCount = Math.clamp(input.getIntOr("stored_count", 0), 0, MAX_COUNT);
        this.storedTemplate = input.read("stored_item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (this.storedTemplate.isEmpty() || this.storedCount <= 0) {
            this.storedTemplate = ItemStack.EMPTY;
            this.storedCount = 0;
        }
    }
}
