package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.UpgradeItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class UpgradeTooltip {

    private UpgradeTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        if (!(stack.getItem() instanceof UpgradeItem upgrade)) {
            return;
        }

        tooltip.add(
            Component.translatable(upgrade.getDescriptionId() + ".desc")
                .withStyle(ChatFormatting.GRAY)
        );

        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".max", upgrade.getMaxInstalledCount())
                .withStyle(ChatFormatting.GOLD)
        );
    }
}
