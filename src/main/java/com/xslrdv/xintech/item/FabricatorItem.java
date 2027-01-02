package com.xslrdv.xintech.item;

import java.util.List;

import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;

public class FabricatorItem extends BlockItem {
    public FabricatorItem(Block block, Properties properties) {
        super(
            block,
            properties.stacksTo(1)
                .component(ModDataComponents.STORED_ENERGY.get(), FabricatorBlockEntity.CAPACITY)
        );
    }

    public static int getEnergyUpgradeCount(ItemStack stack) {
        ItemContainerContents contents = stack.getOrDefault(
            ModDataComponents.FABRICATOR_INVENTORY.get(),
            ItemContainerContents.EMPTY
        );
        List<ItemStack> items = contents.itemCopies().toList();
        // Слот 11 — первый слот апгрейдов (energy_upgrade):
        // 0 = charge, 1..9 = input, 10 = output, 11 = energy upgrade
        if (items.size() > 11) {
            ItemStack upgrade = items.get(11);
            if (!upgrade.isEmpty() && upgrade.is(ModItems.ENERGY_UPGRADE.get())) {
                return Math.min(upgrade.getCount(), FabricatorBlockEntity.MAX_ENERGY_UPGRADES);
            }
        }
        return 0;
    }

    public static int getCapacity(ItemStack stack) {
        return FabricatorBlockEntity.CAPACITY
            + getEnergyUpgradeCount(stack) * FabricatorBlockEntity.ENERGY_PER_UPGRADE;
    }

    public static int getStoredEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0);
    }

    public static void setStoredEnergy(ItemStack stack, int energy) {
        stack.set(ModDataComponents.STORED_ENERGY.get(), Math.clamp(energy, 0, getCapacity(stack)));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int cap = getCapacity(stack);
        if (cap <= 0) {
            return 0;
        }
        return Math.min(13, Math.round((float) getStoredEnergy(stack) * 13.0F / (float) cap));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return TooltipColors.ENERGY_BAR;
    }
}