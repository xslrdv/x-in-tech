package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.ItemContainerMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ItemContainerTooltip {

    private ItemContainerTooltip() {}

    // Tooltip in Inventory, item/block
    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable(
                "tooltip." + XInTech.MODID + ".item_container.desc",
                ItemContainerMenu.ROWS,
                ItemContainerMenu.COLS,
                ItemContainerMenu.CONTAINER_SLOTS
            ).withStyle(ChatFormatting.GRAY)
        );
    }
}
