package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.client.ClientEvents;
import com.xslrdv.xintech.item.EnergyShieldItem;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.util.AmountFormatter;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class EnergyShieldTooltip {

    private EnergyShieldTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        List<Component> customLines = new ArrayList<>();

        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".energy_shield.desc")
                .withStyle(ChatFormatting.GRAY)
        );

        // Energy
        int stored = EnergyShieldItem.getStoredEnergy(stack);
        int capacity = EnergyShieldItem.getCapacity(stack);
        Component energyValue = Component.empty()
            .append(Component.literal(AmountFormatter.format(stored)).withStyle(TooltipColors.ENERGY))
            .append(Component.literal(" / " + AmountFormatter.formatEnergy(capacity)).withStyle(TooltipColors.MUTED));

        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".stored_energy", energyValue)
                .withStyle(TooltipColors.ENERGY)
        );

        // Durability
        int maxDamage = stack.getMaxDamage();
        int remainingDurability = Math.max(0, maxDamage - stack.getDamageValue());
        Component durabilityValue = Component.empty()
            .append(Component.literal(String.valueOf(remainingDurability)).withStyle(ChatFormatting.GREEN))
            .append(Component.literal(" / " + maxDamage).withStyle(TooltipColors.MUTED));

        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".durability", durabilityValue)
                .withStyle(ChatFormatting.GREEN)
        );

        List<Component> modules = new ArrayList<>();
        addModuleToTooltip(stack, modules, ModItems.ENERGY_MODULE.get(), EnergyShieldItem.MAX_ENERGY_MODULES);
        addModuleToTooltip(stack, modules, ModItems.ENERGY_SAVING_MODULE.get(), EnergyShieldItem.MAX_ENERGY_SAVING_MODULES);
        addModuleToTooltip(stack, modules, ModItems.THORNS_MODULE.get(), EnergyShieldItem.MAX_THORNS_MODULES);

        if (!modules.isEmpty()) {
            Component joinedModules = ComponentUtils.formatList(modules, Component.literal(", "));
            customLines.add(
                Component.translatable("tooltip." + XInTech.MODID + ".modules", joinedModules)
                    .withStyle(ChatFormatting.GRAY)
            );
        }

        // Blank line + Modification key hint
        customLines.add(Component.empty());
        Component modKey = ClientEvents.MODIFICATION_MENU_KEY != null
            ? ClientEvents.MODIFICATION_MENU_KEY.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW)
            : Component.literal("Z").withStyle(ChatFormatting.YELLOW);
        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".open_modification", modKey)
                .withStyle(ChatFormatting.GRAY)
        );

        int insertIndex = Math.min(1, tooltip.size());
        tooltip.addAll(insertIndex, customLines);
    }

    private static void addModuleToTooltip(
            ItemStack stack,
            List<Component> modules,
            Item moduleItem,
            int maxCount
    ) {
        int count = Math.clamp(EnergyShieldItem.getInstalledModuleCount(stack, moduleItem), 0, maxCount);
        if (count > 0) {
            modules.add(formatModule(stack, moduleItem, count));
        }
    }

    private static Component formatModule(ItemStack stack, Item moduleItem, int count) {
        MutableComponent name = Component.translatable(moduleItem.getDescriptionId() + ".short");
        if (count > 1) {
            name.append(" x" + count);
        }
        if (!EnergyShieldItem.isModuleEnabled(stack, moduleItem)) {
            name.withStyle(ChatFormatting.DARK_RED);
        }
        return name;
    }
}
