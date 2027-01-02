package com.xslrdv.xintech.client.renderer;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidContainerRenderState extends BlockEntityRenderState {
    public FluidStack fluid = FluidStack.EMPTY;
    public int amount = 0;
    public int capacity = 32_000;
}
