package com.xslrdv.xintech.item;

import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class EnergyCellItem extends Item {
    public static final int DEFAULT_CAPACITY = 10_000; // max FE
    public static final int DEFAULT_MAX_INSERT = 50; // FE per one operation
    public static final int DEFAULT_MAX_EXTRACT = 50;

    // For Tiers
    private final int capacity;
    private final int maxInsert;
    private final int maxExtract;

    public EnergyCellItem(Properties properties) {
         this(properties, DEFAULT_CAPACITY, DEFAULT_MAX_INSERT, DEFAULT_MAX_EXTRACT);
    }

    public EnergyCellItem(Properties properties, int capacity, int maxInsert, int maxExtract) {
    super(
        properties.stacksTo(1)
        .component(ModDataComponents.STORED_ENERGY.get(), capacity)
    );
    this.capacity = capacity;
    this.maxInsert = maxInsert;
    this.maxExtract = maxExtract;
}

    public int getCapacity() {
        return this.capacity;
    }

    public int getMaxInsert() {
        return this.maxInsert;
    }

    public int getMaxExtract() {
        return this.maxExtract;
    }

    public static int getStoredEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0);
    }

    public static void setStoredEnergy(ItemStack stack, int energy) {
        int max = stack.getItem() instanceof EnergyCellItem cell ? cell.getCapacity() : DEFAULT_CAPACITY;
        stack.set(ModDataComponents.STORED_ENERGY.get(), Math.clamp(energy, 0, max));
    }


    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        setStoredEnergy(stack, this.capacity); // energy already full when craft and in creative
        return stack;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (this.capacity <= 0) return 0;
        return Math.round((float) getStoredEnergy(stack) * 13.0F / (float) this.capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return TooltipColors.ENERGY_BAR;
    }
}
