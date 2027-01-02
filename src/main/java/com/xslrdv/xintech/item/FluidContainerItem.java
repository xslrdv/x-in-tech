package com.xslrdv.xintech.item;

import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

public class FluidContainerItem extends BlockItem {

    public FluidContainerItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.EMPTY);
        return !content.isEmpty() && content.getAmount() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.EMPTY);
        int amount = content.getAmount();
        if (amount <= 0) {
            return 0;
        }
        return Math.clamp(
            Math.round((float) amount * 13.0F / (float) FluidContainerBlockEntity.CAPACITY),
            1,
            13
        );
    }

    @Override
    public int getBarColor(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.EMPTY);
        FluidStack fluid = content.copy();
        if (fluid.is(Fluids.WATER)) {
            return 0x3F76E4;
        }
        if (fluid.is(Fluids.LAVA)) {
            return 0xD95B16;
        }
        if (fluid.is(NeoForgeMod.MILK.get())) {
            return 0xF5F5F5;
        }
        return 0xE0E0E0;
    }
}
