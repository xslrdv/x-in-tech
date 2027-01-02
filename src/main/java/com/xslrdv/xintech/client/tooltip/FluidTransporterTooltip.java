package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class FluidTransporterTooltip {

    private FluidTransporterTooltip() {}

    // Tooltip in Inventory
    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".fluid_transporter.desc")
                .withStyle(ChatFormatting.GRAY)
        );
    }
}
