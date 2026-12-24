package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.EnergyCellItem;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class EnergyCellTooltip {

    private EnergyCellTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".energy_cell.desc")
                .withStyle(ChatFormatting.GRAY)
        );

        if (stack.getItem() instanceof EnergyCellItem cell) {
            int stored = EnergyCellItem.getStoredEnergy(stack);
            int capacity = cell.getCapacity();
            tooltip.add(
                Component.translatable("tooltip." + XInTech.MODID + ".stored_energy", AmountFormatter.formatEnergy(stored, capacity))
                    .withStyle(ChatFormatting.RED)
            );
        }
    }
}
