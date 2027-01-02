package com.xslrdv.xintech.item;

import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

public class FluidContainerItem extends BlockItem {

    public FluidContainerItem(Block block, Properties properties) {
        super(block, properties.stacksTo(1));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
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
        return TooltipColors.forFluidBar(content.copy());
    }
}
