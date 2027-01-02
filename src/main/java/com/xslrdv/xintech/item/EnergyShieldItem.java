package com.xslrdv.xintech.item;

import java.util.List;

import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

public class EnergyShieldItem extends ShieldItem {
    public static final int DEFAULT_DURABILITY = 2048;
    public static final int BASE_CAPACITY = 10_000;
    public static final int MAX_RECEIVE = 50;

    public static final int MAX_ENERGY_MODULES = 4;
    public static final int ENERGY_PER_MODULE = 10_000;

    public static final int MAX_ENERGY_SAVING_MODULES = 4;
    public static final float ENERGY_REDUCTION_PER_MODULE = 0.1F;

    public static final int ENERGY_COST_PER_DAMAGE = 2;

    public static final int MAX_THORNS_MODULES = 2;
    public static final float THORNS_DAMAGE_PER_MODULE = 1.0F;
    public static final int THORNS_ENERGY_COST = 10;

    public EnergyShieldItem(Item.Properties properties) {
        super(
            properties
                .stacksTo(1)
                .durability(DEFAULT_DURABILITY)
                .component(ModDataComponents.MODULES.get(), ItemContainerContents.EMPTY)
                .component(ModDataComponents.STORED_ENERGY.get(), BASE_CAPACITY)
                .component(ModDataComponents.DISABLED_MODULES.get(), List.of())
        );
    }

    public static int getCapacity(ItemStack stack) {
        return BASE_CAPACITY + getEnergyModules(stack) * ENERGY_PER_MODULE;
    }

    public static int getStoredEnergy(ItemStack stack) {
        return Math.clamp(
            stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), BASE_CAPACITY),
            0,
            getCapacity(stack)
        );
    }

    public static void setStoredEnergy(ItemStack stack, int energy) {
        stack.set(
            ModDataComponents.STORED_ENERGY.get(),
            Math.clamp(energy, 0, getCapacity(stack))
        );
    }

    public static boolean hasEnergy(ItemStack stack) {
        return getStoredEnergy(stack) > 0;
    }

    public static int getDamageCost(ItemStack stack, int damageAmount) {
        int rawCost = damageAmount * ENERGY_COST_PER_DAMAGE;
        int savingModules = getEnergySavingModules(stack);
        if (savingModules <= 0) {
            return rawCost;
        }
        float multiplier = 1.0F - savingModules * ENERGY_REDUCTION_PER_MODULE;
        return Math.max(1, Math.round(rawCost * multiplier));
    }

    public static boolean isModuleEnabled(ItemStack stack, Item moduleItem) {
        Identifier id = BuiltInRegistries.ITEM.getKey(moduleItem);
        return !stack.getOrDefault(ModDataComponents.DISABLED_MODULES.get(), List.of()).contains(id);
    }

    public static int getInstalledModuleCount(ItemStack stack, Item targetModule) {
        ItemContainerContents contents = stack.getOrDefault(
            ModDataComponents.MODULES.get(),
            ItemContainerContents.EMPTY
        );
        int count = 0;
        for (ItemStackTemplate template : contents.nonEmptyItems()) {
            if (template.item().value() == targetModule) {
                count += template.count();
            }
        }
        return count;
    }

    private static int getModuleCount(ItemStack stack, Item targetModule) {
        if (!isModuleEnabled(stack, targetModule)) {
            return 0;
        }
        return getInstalledModuleCount(stack, targetModule);
    }

    public static int getEnergyModules(ItemStack stack) {
        return Math.clamp(getModuleCount(stack, ModItems.ENERGY_MODULE.get()), 0, MAX_ENERGY_MODULES);
    }

    public static int getEnergySavingModules(ItemStack stack) {
        return Math.clamp(getModuleCount(stack, ModItems.ENERGY_SAVING_MODULE.get()), 0, MAX_ENERGY_SAVING_MODULES);
    }

    public static int getThornsModules(ItemStack stack) {
        return Math.clamp(getModuleCount(stack, ModItems.THORNS_MODULE.get()), 0, MAX_THORNS_MODULES);
    }

    public static int getThornsEnergyCost(ItemStack stack) {
        int modules = getThornsModules(stack);
        if (modules <= 0) {
            return 0;
        }
        int rawCost = modules * THORNS_ENERGY_COST;
        int savingModules = getEnergySavingModules(stack);
        if (savingModules <= 0) {
            return rawCost;
        }
        float multiplier = 1.0F - savingModules * ENERGY_REDUCTION_PER_MODULE;
        return Math.max(1, Math.round(rawCost * multiplier));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (hasEnergy(stack)) {
            int capacity = getCapacity(stack);
            if (capacity <= 0) {
                return 0;
            }
            return Math.round(13.0F * getStoredEnergy(stack) / capacity);
        }
        return super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return hasEnergy(stack) ? TooltipColors.ENERGY_BAR : TooltipColors.DURABILITY_BAR;
    }
    
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }
}
