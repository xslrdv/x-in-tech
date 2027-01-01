package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

public final class ItemClusterTooltip {
    private ItemClusterTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable(
                "tooltip." + XInTech.MODID + ".item_cluster.desc",
                ItemClusterBlockEntity.MAX_COUNT
            ).withStyle(ChatFormatting.GRAY)
        );

        ItemContainerContents contents = stack.getOrDefault(ModDataComponents.CLUSTER_ITEM.get(), ItemContainerContents.EMPTY);
        ItemStack storedItem = contents.copyOne();
        int storedCount = stack.getOrDefault(ModDataComponents.CLUSTER_COUNT.get(), 0);

        if (!storedItem.isEmpty() && storedCount > 0) {
            tooltip.add(
                Component.translatable(
                    "tooltip." + XInTech.MODID + ".item_cluster.stored",
                    storedItem.getHoverName(),
                    storedCount
                ).withStyle(ChatFormatting.YELLOW)
            );
        }
    }
}
