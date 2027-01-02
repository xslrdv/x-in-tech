package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.ModuleItem;
import com.xslrdv.xintech.util.AmountFormatter;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ModificationTooltip {

    private ModificationTooltip() {}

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

    public static void renderModuleRowTooltip(
            GuiGraphicsExtractor graphics,
            Font font,
            ItemStack targetItem,
            ItemStack module,
            int count,
            int maxCount,
            int mouseX,
            int mouseY
    ) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(module.getHoverName());

        boolean enabled = ModuleItem.isModuleEnabled(targetItem, module.getItem());
        tooltip.add(
            Component.translatable(
                enabled
                    ? "tooltip." + XInTech.MODID + ".modification.enabled"
                    : "tooltip." + XInTech.MODID + ".modification.disabled"
            ).withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED)
        );

        tooltip.add(
            Component.translatable(module.getItem().getDescriptionId() + ".desc")
                .withStyle(TooltipColors.MUTED)
        );

        tooltip.add(
            Component.translatable(
                "tooltip." + XInTech.MODID + ".modification.installed",
                count,
                maxCount
            ).withStyle(ChatFormatting.GOLD)
        );
        tooltip.add(Component.empty());
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".modification.toggle_hint")
                .withStyle(ChatFormatting.DARK_GRAY)
        );
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".modification.remove_hint")
                .withStyle(ChatFormatting.DARK_GRAY)
        );

        graphics.setComponentTooltipForNextFrame(font, tooltip, mouseX, mouseY);
    }
}
