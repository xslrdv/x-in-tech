package com.xslrdv.xintech.item;

import com.xslrdv.xintech.block.container.entity.EnergyContainerBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class EnergyContainerItem extends BlockItem {

    public EnergyContainerItem(Block block, Properties properties) {
        super(block, properties.stacksTo(1));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int energy = stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0);
        if (energy <= 0) {
            return 0;
        }
        return Math.clamp(
            Math.round((float) energy * 13.0F / (float) EnergyContainerBlockEntity.CAPACITY),
            1,
            13
        );
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return TooltipColors.ENERGY_BAR;
    }
}
