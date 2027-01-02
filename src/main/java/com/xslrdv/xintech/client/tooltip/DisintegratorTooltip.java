package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.client.ClientEvents;
import com.xslrdv.xintech.item.disintegrator.DisintegratorEfficiency;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.item.disintegrator.DisintegratorMode;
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

public final class DisintegratorTooltip {

    private DisintegratorTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        List<Component> customLines = new ArrayList<>();

        // Description
        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".disintegrator.desc")
                .withStyle(ChatFormatting.GRAY)
        );

        // Mode
        DisintegratorMode mode = DisintegratorItem.getMode(stack);
        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".mode", mode.getDisplayName())
                .withStyle(ChatFormatting.GOLD)
        );

        // Efficiency
        DisintegratorEfficiency efficiency = DisintegratorItem.getEfficiency(stack);
        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".efficiency", efficiency.getDisplayName())
                .withStyle(ChatFormatting.AQUA)
        );

        // Energy
        int stored = DisintegratorItem.getStoredEnergy(stack);
        int capacity = DisintegratorItem.getCapacity(stack);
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

        // Modules (only if any are installed)
        List<Component> modules = new ArrayList<>();
        addModuleToTooltip(stack, modules, ModItems.SILK_TOUCH_MODULE.get(), 1);
        addModuleToTooltip(stack, modules, ModItems.HOE_MODULE.get(), 1);
        addModuleToTooltip(stack, modules, ModItems.SHEARS_MODULE.get(), 1);
        addModuleToTooltip(stack, modules, ModItems.UTILITY_MODULE.get(), 1);
        addModuleToTooltip(stack, modules, ModItems.EFFICIENCY_MODULE.get(), DisintegratorItem.MAX_EFFICIENCY_MODULES);
        addModuleToTooltip(stack, modules, ModItems.ENERGY_MODULE.get(), DisintegratorItem.MAX_ENERGY_MODULES);
        addModuleToTooltip(stack, modules, ModItems.ENERGY_SAVING_MODULE.get(), DisintegratorItem.MAX_ENERGY_SAVING_MODULES);
        addModuleToTooltip(stack, modules, ModItems.FORTUNE_MODULE.get(), DisintegratorItem.MAX_FORTUNE_MODULES);
        addModuleToTooltip(stack, modules, ModItems.LOOTING_MODULE.get(), DisintegratorItem.MAX_LOOTING_MODULES);
        addModuleToTooltip(stack, modules, ModItems.DAMAGE_MODULE.get(), DisintegratorItem.MAX_DAMAGE_MODULES);
        addModuleToTooltip(stack, modules, ModItems.ATTACK_SPEED_MODULE.get(), DisintegratorItem.MAX_ATTACK_SPEED_MODULES);
        addModuleToTooltip(stack, modules, ModItems.SWEEP_MODULE.get(), 1);

        if (!modules.isEmpty()) {
            Component joinedModules = ComponentUtils.formatList(modules, Component.literal(", "));
            customLines.add(
                Component.translatable("tooltip." + XInTech.MODID + ".modules", joinedModules)
                    .withStyle(ChatFormatting.GRAY)
            );
        }

        // Blank line + Key hints
        customLines.add(Component.empty());

        Component modeKey = ClientEvents.MODE_MENU_KEY != null
            ? ClientEvents.MODE_MENU_KEY.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW)
            : Component.literal("C").withStyle(ChatFormatting.YELLOW);
        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".open_mode", modeKey)
                .withStyle(ChatFormatting.GRAY)
        );

        Component efficiencyKey = ClientEvents.EFFICIENCY_MENU_KEY != null
            ? ClientEvents.EFFICIENCY_MENU_KEY.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW)
            : Component.literal("V").withStyle(ChatFormatting.YELLOW);
        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".open_efficiency", efficiencyKey)
                .withStyle(ChatFormatting.GRAY)
        );

        Component modKey = ClientEvents.MODIFICATION_MENU_KEY != null
            ? ClientEvents.MODIFICATION_MENU_KEY.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW)
            : Component.literal("Z").withStyle(ChatFormatting.YELLOW);
        customLines.add(
            Component.translatable("tooltip." + XInTech.MODID + ".open_modification", modKey)
                .withStyle(ChatFormatting.GRAY)
        );

        // Vanilla extra tooltip after all "When in Main Hand: Attack Damage / Attack Speed"
        int insertIndex = Math.min(1, tooltip.size());
        tooltip.addAll(insertIndex, customLines);
    }

    private static void addModuleToTooltip(ItemStack stack, List<Component> modules, Item moduleItem, int maxCount) {
        int count = Math.clamp(DisintegratorItem.getInstalledModuleCount(stack, moduleItem), 0, maxCount);
        if (count > 0) {
            modules.add(formatModule(stack, moduleItem, count));
        }
    }

    private static Component formatModule(ItemStack stack, Item moduleItem, int count) {
        MutableComponent name = Component.translatable(moduleItem.getDescriptionId() + ".short");
        if (count > 1) {
            name.append(" x" + count);
        }
        if (!DisintegratorItem.isModuleEnabled(stack, moduleItem)) {
            name.withStyle(ChatFormatting.DARK_RED);
        }
        return name;
    }
}
