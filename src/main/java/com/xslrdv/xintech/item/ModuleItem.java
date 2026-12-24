package com.xslrdv.xintech.item;

import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ModuleItem extends Item {
    private final int maxInstalledCount;
    private final Set<Supplier<? extends Item>> validTargets;

    @SafeVarargs
    public ModuleItem(Properties properties, int maxInstalledCount, Supplier<? extends Item>... validTargets) {
        super(properties.stacksTo(maxInstalledCount));
        this.maxInstalledCount = maxInstalledCount;
        this.validTargets = Set.of(validTargets);
    }

    public int getMaxInstalledCount() {
        return this.maxInstalledCount;
    }

    public Set<Supplier<? extends Item>> getValidTargets() {
        return this.validTargets;
    }

    public boolean canInstallOn(ItemStack target) {
        if (target.isEmpty()) return false;
        for (Supplier<? extends Item> supplier : this.validTargets) {
            if (target.is(supplier.get())) {
                return true;
            }
        }
        return false;
    }

    //#region Static helpers for ModDataComponents.MODULES
    public static boolean isValidModule(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ModuleItem;
    }

    public static int getMaxCount(ItemStack module) {
        if (module.getItem() instanceof ModuleItem moduleItem) {
            return moduleItem.getMaxInstalledCount();
        }
        return 0;
    }

    public static boolean canInstallOn(ItemStack target, ItemStack module) {
        if (target.isEmpty() || !(module.getItem() instanceof ModuleItem moduleItem)) {
            return false;
        }
        return moduleItem.canInstallOn(target);
    }

    public static List<ItemStack> getModules(ItemStack target) {
        if (target.isEmpty()) return new ArrayList<>();

        ItemContainerContents contents = target.getOrDefault(ModDataComponents.MODULES.get(), ItemContainerContents.EMPTY);
        return new ArrayList<>(contents.nonEmptyItemCopyStream().toList());
    }

    public static int getInstalledCount(ItemStack target, Item moduleItem) {
        for (ItemStack stack : getModules(target)) {
            if (stack.is(moduleItem)) {
                return stack.getCount();
            }
        }
        return 0;
    }

    public static boolean tryInstallOne(ItemStack target, ItemStack moduleToInstall) {
        if (!canInstallOn(target, moduleToInstall)) return false;

        int max = getMaxCount(moduleToInstall);
        List<ItemStack> modules = getModules(target);

        for (ItemStack existing : modules) {
            if (ItemStack.isSameItem(existing, moduleToInstall)) {
                if (existing.getCount() >= max) {
                    return false;
                }
                existing.grow(1);
                target.set(ModDataComponents.MODULES.get(), ItemContainerContents.fromItems(modules));
                if (target.getItem() instanceof DisintegratorItem) {
                    DisintegratorItem.updateAttributeModifiers(target);
                }
                return true;
            }
        }

        if (max <= 0) return false;
        modules.add(moduleToInstall.copyWithCount(1));
        target.set(ModDataComponents.MODULES.get(), ItemContainerContents.fromItems(modules));
        if (target.getItem() instanceof DisintegratorItem) {
            DisintegratorItem.updateAttributeModifiers(target);
        }
        return true;
    }

    public static ItemStack removeOne(ItemStack target, int listIndex) {
        List<ItemStack> modules = getModules(target);
        if (listIndex < 0 || listIndex >= modules.size()) {
            return ItemStack.EMPTY;
        }

        ItemStack existing = modules.get(listIndex);
        ItemStack removed = existing.split(1);
        if (existing.isEmpty()) {
            modules.remove(listIndex);
        }

        if (modules.isEmpty()) {
            target.remove(ModDataComponents.MODULES.get());
        } else {
            target.set(ModDataComponents.MODULES.get(), ItemContainerContents.fromItems(modules));
        }

        if (target.getItem() instanceof DisintegratorItem) {
            DisintegratorItem.updateAttributeModifiers(target);
        }
        return removed;
    }

    
    public static boolean isModuleEnabled(ItemStack target, Item moduleItem) {
        if (target.isEmpty()) return false;
        List<Identifier> disabled = target.getOrDefault(ModDataComponents.DISABLED_MODULES.get(), List.of());
        Identifier id = BuiltInRegistries.ITEM.getKey(moduleItem);
        return !disabled.contains(id);
    }

    public static void setModuleEnabled(ItemStack target, Item moduleItem, boolean enabled) {
        if (target.isEmpty()) return;

        Identifier id = BuiltInRegistries.ITEM.getKey(moduleItem);
        List<Identifier> disabled = new ArrayList<>(
            target.getOrDefault(ModDataComponents.DISABLED_MODULES.get(), List.of())
        );

        if (enabled) {
            disabled.remove(id);
        } else if (!disabled.contains(id)) {
            disabled.add(id);
        }

        if (disabled.isEmpty()) {
            target.remove(ModDataComponents.DISABLED_MODULES.get());
        } else {
            target.set(ModDataComponents.DISABLED_MODULES.get(), disabled);
        }
    }

    public static void toggleModule(ItemStack target, Item moduleItem) {
        boolean currentlyEnabled = isModuleEnabled(target, moduleItem);
        setModuleEnabled(target, moduleItem, !currentlyEnabled);
    }
    //#endregion
}
