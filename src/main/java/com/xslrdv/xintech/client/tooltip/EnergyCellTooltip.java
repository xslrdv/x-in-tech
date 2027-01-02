package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.EnergyCellItem;
import com.xslrdv.xintech.util.AmountFormatter;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class EnergyCellTooltip {

    private EnergyCellTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".energy_cell.desc")
                .withStyle(TooltipColors.MUTED)
        );

        if (stack.getItem() instanceof EnergyCellItem cell) {
            int stored = EnergyCellItem.getStoredEnergy(stack);
            int capacity = cell.getCapacity();

            Component energyValue = Component.empty()
                .append(Component.literal(AmountFormatter.format(stored)).withStyle(TooltipColors.ENERGY))
                .append(Component.literal(" / " + AmountFormatter.formatEnergy(capacity)).withStyle(TooltipColors.MUTED));

            tooltip.add(
                Component.translatable("tooltip." + XInTech.MODID + ".stored_energy", energyValue)
                    .withStyle(TooltipColors.ENERGY)
            );
        }
    }
}
