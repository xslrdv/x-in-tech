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
        String formatted = AmountFormatter.formatFluid(fluid.getAmount(), FluidContainerBlockEntity.CAPACITY);

        int splitIndex = formatted.indexOf(" / ");
        String amountPart = splitIndex != -1 ? formatted.substring(0, splitIndex) : formatted;
        String restPart = splitIndex != -1 ? formatted.substring(splitIndex) : "";

        Component line = Component.empty()
            .append(fluid.getHoverName().copy().withStyle(color))
            .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(amountPart).withStyle(ChatFormatting.WHITE))
            .append(Component.literal(restPart).withStyle(ChatFormatting.GRAY));

        tooltip.add(line);
    }
    }

    private static ChatFormatting getFluidColor(FluidStack fluid) {
        if (fluid.is(Fluids.WATER)) {
            return ChatFormatting.BLUE;
        }
        if (fluid.is(Fluids.LAVA)) {
            return ChatFormatting.GOLD;
        }
        return ChatFormatting.WHITE;
    }
}
