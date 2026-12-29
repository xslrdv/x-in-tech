package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.ModuleItem;
import com.xslrdv.xintech.registry.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

public final class ModuleTooltip {

    // The required order
    private static final List<Supplier<? extends Item>> TARGET_ORDER = List.of(
        ModItems.DISINTEGRATOR,
        ModItems.ENERGY_SHIELD
    );

    private ModuleTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        if (!(stack.getItem() instanceof ModuleItem module)) {
            return;
        }

        List<Item> sortedTargets = new ArrayList<>();
        for (Supplier<? extends Item> supplier : module.getValidTargets()) {
            sortedTargets.add(supplier.get());
        }
        sortedTargets.sort(Comparator.comparingInt(ModuleTooltip::getOrderIndex));

        MutableComponent targetNames = Component.empty();
        boolean first = true;
        for (Item item : sortedTargets) {
            if (!first) {
                targetNames.append(", ");
            }
            targetNames.append(Component.translatable(item.getDescriptionId()));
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

    private static int getOrderIndex(Item item) {
        for (int i = 0; i < TARGET_ORDER.size(); i++) {
            if (TARGET_ORDER.get(i).get() == item) {
                return i;
            }
        }
        // Everything not included in the TARGET_ORDER list will automatically be moved to the end.
        return Integer.MAX_VALUE;
    }
}
