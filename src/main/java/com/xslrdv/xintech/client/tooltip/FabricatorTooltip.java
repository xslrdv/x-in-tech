package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.item.FabricatorItem;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class FabricatorTooltip {

    private FabricatorTooltip() {}

    // Tooltip in Inventory, item/block
    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".fabricator.desc")
                .withStyle(ChatFormatting.GRAY)
        );

        int stored = FabricatorItem.getStoredEnergy(stack);
        int capacity = FabricatorBlockEntity.CAPACITY;
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".stored_energy", AmountFormatter.formatEnergy(stored, capacity))
                .withStyle(ChatFormatting.RED)
        );
    }

    // Tooltip for line of energy in GUI FabricatorScreen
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

    // Tooltip for item in ghost recipe/item
    public static void renderItemStackTooltip(
            GuiGraphicsExtractor graphics,
            Font font,
            ItemStack stack,
            int mouseX,
            int mouseY
    ) {
        if (!stack.isEmpty()) {
            graphics.setTooltipForNextFrame(font, stack, mouseX, mouseY);
        }
    }
}
