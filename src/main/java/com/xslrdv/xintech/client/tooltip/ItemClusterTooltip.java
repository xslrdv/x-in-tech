package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

public final class ItemClusterTooltip {
    private ItemClusterTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".item_cluster.desc")
                .withStyle(TooltipColors.MUTED)
        );

        ItemContainerContents contents = stack.getOrDefault(ModDataComponents.CLUSTER_ITEM.get(), ItemContainerContents.EMPTY);
        ItemStack storedItem = contents.copyOne();
        int storedCount = stack.getOrDefault(ModDataComponents.CLUSTER_COUNT.get(), 0);

        if (!storedItem.isEmpty() && storedCount > 0) {
            Component line = Component.empty()
                .append(
                    Component.translatable(
                        "tooltip." + XInTech.MODID + ".item_cluster.stored",
                        storedItem.getHoverName(),
                        storedCount
                    ).withStyle(ChatFormatting.YELLOW)
                )
                .append(Component.literal(" / " + ItemClusterBlockEntity.MAX_COUNT).withStyle(TooltipColors.MUTED));

            tooltip.add(line);
        } else {
            Component line = Component.empty()
                .append(
                    Component.translatable(
                        "tooltip." + XInTech.MODID + ".item_cluster.stored",
                        Component.translatable("tooltip." + XInTech.MODID + ".item_title"),
                        0
                    )
                )
                .append(Component.literal(" / " + ItemClusterBlockEntity.MAX_COUNT))
                .withStyle(TooltipColors.MUTED);

            tooltip.add(line);
        }
    }
}
