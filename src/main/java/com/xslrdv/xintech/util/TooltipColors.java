package com.xslrdv.xintech.util;

import net.minecraft.ChatFormatting;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;

public final class TooltipColors {
    private TooltipColors() {}

    // Basic logic colors
    public static final ChatFormatting ENERGY = ChatFormatting.RED;
    public static final ChatFormatting VALUE  = ChatFormatting.WHITE;
    public static final ChatFormatting MUTED  = ChatFormatting.GRAY;

    // Fluid colors
    public static final ChatFormatting WATER = ChatFormatting.BLUE;
    public static final ChatFormatting LAVA  = ChatFormatting.GOLD;
    public static final ChatFormatting FLUID_DEFAULT = ChatFormatting.WHITE;

    // ARGB for renderer
    public static final int WATER_RENDER = 0xCC3F76E4;
    public static final int LAVA_RENDER  = 0xE6D95B16;
    public static final int MILK_RENDER  = 0xE6F5F5F5;
    public static final int FLUID_DEFAULT_RENDER = 0xCCE0E0E0;

    // RGB for item bar (getBarColor)
    public static final int ENERGY_BAR = 0xFF3333;
    public static final int DURABILITY_BAR = 0x00FF00;
    public static final int ITEM_BAR   = 0xFFFF55;

    public static final int WATER_BAR         = 0x3F76E4;
    public static final int LAVA_BAR          = 0xD95B16;
    public static final int MILK_BAR          = 0xF5F5F5;
    public static final int FLUID_DEFAULT_BAR = 0xE0E0E0;

    public static int forFluidBar(FluidStack fluid) {
        if (fluid.is(Fluids.WATER)) {
            return WATER_BAR;
        }
        if (fluid.is(Fluids.LAVA)) {
            return LAVA_BAR;
        }
        if (fluid.is(NeoForgeMod.MILK.get())) {
            return MILK_BAR;
        }
        return FLUID_DEFAULT_BAR;
    }

    public static ChatFormatting forFluid(FluidStack fluid) {
        if (fluid.is(Fluids.WATER)) {
            return WATER;
        }
        if (fluid.is(Fluids.LAVA)) {
            return LAVA;
        }
        return FLUID_DEFAULT;
    }

    public static int forFluidRender(FluidStack fluid) {
        if (fluid.is(Fluids.WATER)) {
            return WATER_RENDER;
        }
        if (fluid.is(Fluids.LAVA)) {
            return LAVA_RENDER;
        }
        if (fluid.is(NeoForgeMod.MILK.get())) {
            return MILK_RENDER;
        }
        return FLUID_DEFAULT_RENDER;
    }
}
