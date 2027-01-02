package com.xslrdv.xintech.item;

import com.xslrdv.xintech.block.container.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ItemClusterItem extends BlockItem {

    public ItemClusterItem(Block block, Properties properties) {
        super(block, properties.stacksTo(1));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.CLUSTER_COUNT.get(), 0) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int count = stack.getOrDefault(ModDataComponents.CLUSTER_COUNT.get(), 0);
        if (count <= 0) {
            return 0;
        }
        return Math.clamp(
            Math.round((float) count * 13.0F / (float) ItemClusterBlockEntity.MAX_COUNT),
            1,
            13
        );
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return TooltipColors.ITEM_BAR;
    }
}
