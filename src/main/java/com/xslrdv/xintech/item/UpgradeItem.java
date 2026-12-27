package com.xslrdv.xintech.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Set;
import java.util.function.Supplier;

public class UpgradeItem extends Item {
    private final int maxInstalledCount;
    private final Set<Supplier<? extends Item>> validTargets;

    @SafeVarargs
    public UpgradeItem(Properties properties, int maxInstalledCount, Supplier<? extends Item>... validTargets) {
        super(properties.stacksTo(maxInstalledCount));
        this.maxInstalledCount = maxInstalledCount;
        this.validTargets = Set.of(validTargets);
    }

    public int getMaxInstalledCount() {
        return this.maxInstalledCount;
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
}
