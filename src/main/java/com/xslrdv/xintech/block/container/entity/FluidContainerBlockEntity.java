package com.xslrdv.xintech.block.container.entity;

import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import org.jetbrains.annotations.Nullable;

public class FluidContainerBlockEntity extends BlockEntity {
    public static final int CAPACITY = 32_000;

    private final FluidStacksResourceHandler tank = new FluidStacksResourceHandler(1, CAPACITY) {
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            setChanged();
        }
    };

    public FluidContainerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_CONTAINER.get(), pos, state);
    }

    public FluidStacksResourceHandler getTank() {
        return this.tank;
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
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        FluidStack fluid = input.read("stored_fluid", FluidStack.CODEC).orElse(FluidStack.EMPTY);
        setFluidSafe(fluid);
    }
}
