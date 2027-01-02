package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.EnergyContainerBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.AmountFormatter;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class EnergyContainerTooltip {

    private EnergyContainerTooltip() {}

    // Tooltip in Inventory, item/block
    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".energy_container.desc")
                .withStyle(TooltipColors.MUTED)
        );

        int stored = stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0);
        int capacity = EnergyContainerBlockEntity.CAPACITY;

        Component energyValue = Component.empty()
            .append(Component.literal(AmountFormatter.format(stored)).withStyle(TooltipColors.ENERGY))
            .append(Component.literal(" / " + AmountFormatter.formatEnergy(capacity)).withStyle(TooltipColors.MUTED));

        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".stored_energy", energyValue)
                .withStyle(TooltipColors.ENERGY)
        );
    }

    // Tooltip for energy bars in GUI EnergyContainerScreen
    public static void renderEnergyBarTooltip(
            GuiGraphicsExtractor graphics,
            Font font,
            int energy,
            int maxEnergy,
            int mouseX,
            int mouseY
    ) {
        Component title = Component.translatable("tooltip." + XInTech.MODID + ".energy_title")
            .withStyle(TooltipColors.ENERGY);
        Component amount = Component.empty()
            .append(Component.literal(AmountFormatter.format(energy)).withStyle(TooltipColors.ENERGY))
            .append(Component.literal(" / " + AmountFormatter.formatEnergy(maxEnergy)).withStyle(TooltipColors.MUTED));

        graphics.setComponentTooltipForNextFrame(font, List.of(title, amount), mouseX, mouseY);
    }
}
