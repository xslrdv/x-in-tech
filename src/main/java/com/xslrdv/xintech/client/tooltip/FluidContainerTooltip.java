package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import java.util.List;

public final class FluidContainerTooltip {
    private FluidContainerTooltip() {}

    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".fluid_container.desc")
                .withStyle(ChatFormatting.GRAY)
        );

        SimpleFluidContent content = stack.getOrDefault(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.EMPTY);
        FluidStack fluid = content.copy();

        if (!fluid.isEmpty()) {
            ChatFormatting color = getFluidColor(fluid);
            tooltip.add(
                Component.translatable(
                    "tooltip." + XInTech.MODID + ".stored_fluid",
                    fluid.getHoverName().copy().withStyle(color),
                    AmountFormatter.formatFluid(fluid.getAmount(), FluidContainerBlockEntity.CAPACITY)
                ).withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltip.add(
                Component.translatable(
                    "tooltip." + XInTech.MODID + ".capacity",
                    AmountFormatter.formatFluid(FluidContainerBlockEntity.CAPACITY)
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }

    private static ChatFormatting getFluidColor(FluidStack fluid) {
        if (fluid.is(Fluids.WATER)) {
            return ChatFormatting.AQUA;
        }
        if (fluid.is(Fluids.LAVA)) {
            return ChatFormatting.GOLD;
        }
        return ChatFormatting.WHITE;
    }
}
