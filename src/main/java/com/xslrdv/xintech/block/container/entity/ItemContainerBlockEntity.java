package com.xslrdv.xintech.block.container.entity;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.ItemContainerMenu;
import com.xslrdv.xintech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ItemContainerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOTS = 7 * 10;

    private final SimpleContainer container = new SimpleContainer(SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            ItemContainerBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(ItemContainerBlockEntity.this, player);
        }
    };

    public ItemContainerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_CONTAINER.get(), pos, state);
    }

    public Container getContainer() {
        return this.container;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block." + XInTech.MODID + ".item_container");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ItemContainerMenu(containerId, playerInventory, this.container);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        List<ItemStack> items = new ArrayList<>(SLOTS);
        for (int i = 0; i < SLOTS; i++) {
            items.add(this.container.getItem(i).copy());
        }
        output.store("inventory", ItemContainerContents.CODEC, ItemContainerContents.fromItems(items));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read("inventory", ItemContainerContents.CODEC).ifPresent(contents -> {
            List<ItemStack> items = contents.itemCopies().toList();
            for (int i = 0; i < SLOTS; i++) {
                this.container.setItem(i, items.size() > i ? items.get(i).copy() : ItemStack.EMPTY);
            }
        });
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && !this.level.isClientSide()) {
            Containers.dropContents(this.level, pos, this.container);
        }
        super.preRemoveSideEffects(pos, state);
    }
}
