package com.xslrdv.xintech.block.container.entity;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.FluidContainerMenu;
import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public class FluidContainerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int CAPACITY = 32_000;
    public static final int INPUT_SLOT = FluidContainerMenu.INPUT_SLOT;
    public static final int OUTPUT_SLOT = FluidContainerMenu.OUTPUT_SLOT;

    private final FluidStacksResourceHandler tank = new FluidStacksResourceHandler(1, CAPACITY) {
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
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
            processSlots();
            FluidContainerBlockEntity.this.setChanged();
        }
    };

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> tank.getAmountAsInt(0);
                case 1 -> CAPACITY;
                case 2 -> {
                    FluidResource res = tank.getResource(0);
                    yield res.isEmpty() ? -1 : BuiltInRegistries.FLUID.getId(res.getFluid());
                }
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // server sync
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    private boolean processingSlots = false;

    public FluidContainerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_CONTAINER.get(), pos, state);
    }

    public FluidStacksResourceHandler getTank() {
        return this.tank;
    }

    public SimpleContainer getSlots() {
        return this.slots;
    }

    public ContainerData getData() {
        return this.data;
    }

    @Nullable
    public ResourceHandler<FluidResource> getFluidHandlerForSide(@Nullable Direction side) {
        if (side == Direction.UP || side == Direction.DOWN) {
            return this.tank;
        }
        return null;
    }

    public FluidStack getFluid() {
        return this.tank.getResource(0).toStack(this.tank.getAmountAsInt(0));
    }

    public static boolean canInsertIntoInputSlot(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.WATER_BUCKET) || stack.is(Items.LAVA_BUCKET) || stack.is(Items.MILK_BUCKET)) {
            return true;
        }
        ResourceHandler<FluidResource> handler = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
        if (handler == null) {
            return false;
        }
        try (Transaction tx = Transaction.openRoot()) {
            for (int i = 0; i < handler.size(); i++) {
                FluidResource resource = handler.getResource(i);
                if (!resource.isEmpty() && handler.extract(i, resource, Integer.MAX_VALUE, tx) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean canInsertIntoOutputSlot(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.BUCKET)) {
            return true;
        }
        ResourceHandler<FluidResource> handler = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
        if (handler == null) {
            return false;
        }
        for (int i = 0; i < handler.size(); i++) {
            if (handler.getAmountAsLong(i) < handler.getCapacityAsLong(i, handler.getResource(i))) {
                return true;
            }
        }
        return false;
    }

    private void processSlots() {
        if (this.level == null || this.level.isClientSide() || this.processingSlots) {
            return;
        }
        this.processingSlots = true;
        try {
            // Left Slot +
            ItemStack inStack = this.slots.getItem(INPUT_SLOT);
            if (!inStack.isEmpty()) {
                FluidResource vanillaFluid = FluidResource.EMPTY;
                if (inStack.is(Items.WATER_BUCKET)) {
                    vanillaFluid = FluidResource.of(Fluids.WATER);
                } else if (inStack.is(Items.LAVA_BUCKET)) {
                    vanillaFluid = FluidResource.of(Fluids.LAVA);
                } else if (inStack.is(Items.MILK_BUCKET)) {
                    vanillaFluid = FluidResource.of(NeoForgeMod.MILK.get());
                }

                if (!vanillaFluid.isEmpty()) {
                    try (Transaction tx = Transaction.openRoot()) {
                        int inserted = this.tank.insert(0, vanillaFluid, 1000, tx);
                        if (inserted == 1000) {
                            tx.commit();
                            this.slots.setItem(INPUT_SLOT, new ItemStack(Items.BUCKET));
                        }
                    }
                } else {
                    ItemStack inCopy = inStack.copyWithCount(1);
                    ResourceHandler<FluidResource> itemHandler = inCopy.getCapability(
                        Capabilities.Fluid.ITEM, ItemAccess.forStack(inCopy)
                    );
                    if (itemHandler != null) {
                        try (Transaction tx = Transaction.openRoot()) {
                            FluidResource res = itemHandler.getResource(0);
                            if (!res.isEmpty()) {
                                int available = itemHandler.extract(0, res, CAPACITY, tx);
                                if (available > 0 && this.tank.insert(0, res, available, tx) == available) {
                                    tx.commit();
                                    this.slots.setItem(INPUT_SLOT, inCopy);
                                }
                            }
                        }
                    }
                }
            }

            // Right Slot -
            ItemStack outStack = this.slots.getItem(OUTPUT_SLOT);
            if (!outStack.isEmpty()) {
                FluidResource tankFluid = this.tank.getResource(0);
                int tankAmount = this.tank.getAmountAsInt(0);

                if (!tankFluid.isEmpty() && tankAmount > 0) {
                    if (outStack.is(Items.BUCKET) && tankAmount >= 1000) {
                        ItemStack filled = ItemStack.EMPTY;
                        if (tankFluid.is(Fluids.WATER)) {
                            filled = new ItemStack(Items.WATER_BUCKET);
                        } else if (tankFluid.is(Fluids.LAVA)) {
                            filled = new ItemStack(Items.LAVA_BUCKET);
                        } else if (tankFluid.is(NeoForgeMod.MILK.get())) {
                            filled = new ItemStack(Items.MILK_BUCKET);
                        }

                        if (!filled.isEmpty()) {
                            try (Transaction tx = Transaction.openRoot()) {
                                int extracted = this.tank.extract(0, tankFluid, 1000, tx);
                                if (extracted == 1000) {
                                    tx.commit();
                                    this.slots.setItem(OUTPUT_SLOT, filled);
                                }
                            }
                        }
                    } else {
                        ItemStack outCopy = outStack.copyWithCount(1);
                        ResourceHandler<FluidResource> itemHandler = outCopy.getCapability(
                            Capabilities.Fluid.ITEM, ItemAccess.forStack(outCopy)
                        );
                        if (itemHandler != null) {
                            try (Transaction tx = Transaction.openRoot()) {
                                int inserted = itemHandler.insert(0, tankFluid, tankAmount, tx);
                                if (inserted > 0 && this.tank.extract(0, tankFluid, inserted, tx) == inserted) {
                                    tx.commit();
                                    this.slots.setItem(OUTPUT_SLOT, outCopy);
                                }
                            }
                        }
                    }
                }
            }
        } finally {
            this.processingSlots = false;
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block." + XInTech.MODID + ".fluid_container");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FluidContainerMenu(containerId, playerInventory, this.slots, this.data, this);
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
        FluidStack fluid = getFluid();
        if (!fluid.isEmpty()) {
            tag.store("stored_fluid", FluidStack.CODEC, fluid);
        }
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void setFluidSafe(FluidStack stack) {
        if (stack.isEmpty() || stack.getAmount() <= 0) {
            this.tank.set(0, FluidResource.EMPTY, 0);
            return;
        }
        int clampedAmount = Math.min(stack.getAmount(), CAPACITY);
        this.tank.set(0, FluidResource.of(stack), clampedAmount);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        SimpleFluidContent content = components.getOrDefault(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.EMPTY);
        setFluidSafe(content.copy());
        setChanged();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        FluidStack fluid = getFluid();
        if (!fluid.isEmpty()) {
            components.set(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.copyOf(fluid));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        FluidStack fluid = getFluid();
        if (!fluid.isEmpty()) {
            output.store("stored_fluid", FluidStack.CODEC, fluid);
        }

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

        FluidStack fluid = input.read("stored_fluid", FluidStack.CODEC).orElse(FluidStack.EMPTY);
        setFluidSafe(fluid);

        this.processingSlots = true;
        try {
            ItemStack inStack = input.read("input_slot", ItemStack.CODEC).orElse(ItemStack.EMPTY);
            ItemStack outStack = input.read("output_slot", ItemStack.CODEC).orElse(ItemStack.EMPTY);
            this.slots.setItem(INPUT_SLOT, inStack);
            this.slots.setItem(OUTPUT_SLOT, outStack);
        } finally {
            this.processingSlots = false;
        }
    }
}
