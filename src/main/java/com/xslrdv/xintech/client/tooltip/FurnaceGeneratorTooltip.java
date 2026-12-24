package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.entity.FurnaceGeneratorBlockEntity;
import com.xslrdv.xintech.item.FurnaceGeneratorItem;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class FurnaceGeneratorTooltip {

    private FurnaceGeneratorTooltip() {}

    // Tooltip in Inventory, item/block
    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".furnace_generator.desc")
                .withStyle(ChatFormatting.GRAY)
        );

        int stored = FurnaceGeneratorItem.getStoredEnergy(stack);
        int capacity = FurnaceGeneratorBlockEntity.CAPACITY;
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".stored_energy", AmountFormatter.formatEnergy(stored, capacity))
                .withStyle(ChatFormatting.RED)
        );
    }

    // Tooltip for line of energy in GUI FurnaceGeneratorScreen
    public static void renderEnergyBarTooltip(
            GuiGraphicsExtractor graphics,
            Font font,
            int energy,
            int maxEnergy,
            int mouseX,
            int mouseY
    ) {
        Component title = Component.translatable("tooltip." + XInTech.MODID + ".energy_title")
            .withStyle(ChatFormatting.WHITE);
        Component amount = Component.literal(AmountFormatter.formatEnergy(energy, maxEnergy))
            .withStyle(ChatFormatting.GRAY);

        graphics.setComponentTooltipForNextFrame(font, List.of(title, amount), mouseX, mouseY);
    }
}
