package com.xslrdv.xintech.item;

import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class FabricatorItem extends BlockItem {
    public FabricatorItem(Block block, Properties properties) {
        super(
            block,
            properties.stacksTo(1)
                .component(ModDataComponents.STORED_ENERGY.get(), FabricatorBlockEntity.CAPACITY)
        );
    }

    public static int getStoredEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0);
    }

    public static void setStoredEnergy(ItemStack stack, int energy) {
        stack.set(ModDataComponents.STORED_ENERGY.get(), Math.clamp(energy, 0, FabricatorBlockEntity.CAPACITY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round((float) getStoredEnergy(stack) * 13.0F / (float) FabricatorBlockEntity.CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF3333;
    }
}
