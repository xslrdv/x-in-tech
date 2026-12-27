package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.ModuleItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

public final class ModuleTooltip {

    private ModuleTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        if (!(stack.getItem() instanceof ModuleItem module)) {
            return;
        }

        MutableComponent targetNames = Component.empty();
        boolean first = true;
        for (Supplier<? extends Item> supplier : module.getValidTargets()) {
            if (!first) {
                targetNames.append(", ");
            }
            targetNames.append(Component.translatable(supplier.get().getDescriptionId()));
            first = false;
        }

        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".target", targetNames)
                .withStyle(ChatFormatting.DARK_AQUA)
        );

        tooltip.add(
            Component.translatable(module.getDescriptionId() + ".desc")
                .withStyle(ChatFormatting.GRAY)
        );

        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".max", module.getMaxInstalledCount())
                .withStyle(ChatFormatting.GOLD)
        );
    }
}
