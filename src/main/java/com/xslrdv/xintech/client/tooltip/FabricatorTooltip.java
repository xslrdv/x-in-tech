package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.item.FabricatorItem;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.util.AmountFormatter;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;

public final class FabricatorTooltip {

    private FabricatorTooltip() {}

    // Tooltip in Inventory, item/block
    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".fabricator.desc")
                .withStyle(TooltipColors.MUTED)
        );

        int stored = FabricatorItem.getStoredEnergy(stack);
        int capacity = FabricatorItem.getCapacity(stack);

        Component energyValue = Component.empty()
            .append(Component.literal(AmountFormatter.format(stored)).withStyle(TooltipColors.ENERGY))
            .append(Component.literal(" / " + AmountFormatter.formatEnergy(capacity)).withStyle(TooltipColors.MUTED));

        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".stored_energy", energyValue)
                .withStyle(TooltipColors.ENERGY)
        );

        // Upgrades (only if any are installed)
        ItemContainerContents contents = stack.getOrDefault(
            ModDataComponents.FABRICATOR_INVENTORY.get(),
            ItemContainerContents.EMPTY
        );
        List<ItemStack> items = contents.itemCopies().toList();

        List<Component> upgrades = new ArrayList<>();
        // Upgrade slots in FABRICATOR_INVENTORY:
        // 0 = charge, 1..9 = input, 10 = output, 11 = energy, 12 = speed, 13 = sound
        addUpgradeToTooltip(items, 11, upgrades, ModItems.ENERGY_UPGRADE.get(), FabricatorBlockEntity.MAX_ENERGY_UPGRADES);
        addUpgradeToTooltip(items, 12, upgrades, ModItems.SPEED_UPGRADE.get(), 4);
        addUpgradeToTooltip(items, 13, upgrades, ModItems.SOUND_UPGRADE.get(), 1);

        if (!upgrades.isEmpty()) {
            Component joinedUpgrades = ComponentUtils.formatList(upgrades, Component.literal(", "));
            tooltip.add(
                Component.translatable("tooltip." + XInTech.MODID + ".upgrades", joinedUpgrades)
                    .withStyle(ChatFormatting.GRAY)
            );
        }

        // Check if charge (0), input grid (1..9), or output (10) slots contain any items
        boolean hasItems = false;
        int checkLimit = Math.min(items.size(), 11);
        for (int i = 0; i < checkLimit; i++) {
            if (!items.get(i).isEmpty()) {
                hasItems = true;
                break;
            }
        }

        if (hasItems) {
            tooltip.add(
                Component.translatable("tooltip." + XInTech.MODID + ".has_items")
                    .withStyle(ChatFormatting.YELLOW)
            );
        }
    }

    private static void addUpgradeToTooltip(
            List<ItemStack> items,
            int slotIndex,
            List<Component> upgrades,
            Item upgradeItem,
            int maxCount
    ) {
        if (items.size() <= slotIndex) {
            return;
        }
        ItemStack stack = items.get(slotIndex);
        if (stack.isEmpty() || !stack.is(upgradeItem)) {
            return;
        }
        int count = Math.clamp(stack.getCount(), 0, maxCount);
        if (count > 0) {
            MutableComponent name = Component.translatable(upgradeItem.getDescriptionId() + ".short");
            if (count > 1) {
                name.append(" x" + count);
            }
            upgrades.add(name);
        }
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
            .withStyle(TooltipColors.ENERGY);
        Component amount = Component.empty()
            .append(Component.literal(AmountFormatter.format(energy)).withStyle(TooltipColors.ENERGY))
            .append(Component.literal(" / " + AmountFormatter.formatEnergy(maxEnergy)).withStyle(TooltipColors.MUTED));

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
