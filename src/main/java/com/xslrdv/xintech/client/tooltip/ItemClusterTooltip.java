package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.AmountFormatter;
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
            Component name = storedItem.getHoverName().copy().withStyle(ChatFormatting.YELLOW);
            Component value = Component.empty()
                .append(Component.literal(AmountFormatter.format(storedCount)).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(" / " + AmountFormatter.format(ItemClusterBlockEntity.MAX_COUNT)).withStyle(TooltipColors.MUTED));

            tooltip.add(
                Component.translatable("tooltip." + XInTech.MODID + ".stored_item.stored", name, value)
                    .withStyle(ChatFormatting.YELLOW)
            );
        } else {
            Component name = Component.translatable("tooltip." + XInTech.MODID + ".item_title")
                .withStyle(TooltipColors.MUTED);
            Component value = Component.empty()
                .append(Component.literal(AmountFormatter.format(0)).withStyle(TooltipColors.MUTED))
                .append(Component.literal(" / " + AmountFormatter.format(ItemClusterBlockEntity.MAX_COUNT)).withStyle(TooltipColors.MUTED));

            tooltip.add(
                Component.translatable("tooltip." + XInTech.MODID + ".stored_item.stored", name, value)
                    .withStyle(TooltipColors.MUTED)
            );
        }
    }
}
