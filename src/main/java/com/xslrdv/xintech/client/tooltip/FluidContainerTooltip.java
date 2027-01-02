package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.util.AmountFormatter;
import com.xslrdv.xintech.util.TooltipColors;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import java.util.List;

public final class FluidContainerTooltip {
    private FluidContainerTooltip() {}

    // Tooltip in Inventory, item/block
    public static void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(
            Component.translatable("tooltip." + XInTech.MODID + ".fluid_container.desc")
                .withStyle(TooltipColors.MUTED)
        );

        SimpleFluidContent content = stack.getOrDefault(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.EMPTY);
        FluidStack fluid = content.copy();

        if (!fluid.isEmpty()) {
            ChatFormatting color = TooltipColors.forFluid(fluid);

            Component name = fluid.getHoverName().copy().withStyle(color);
            Component value = Component.empty()
                .append(Component.literal(AmountFormatter.format(fluid.getAmount())).withStyle(color))
                .append(Component.literal(" / " + AmountFormatter.formatFluid(FluidContainerBlockEntity.CAPACITY)).withStyle(TooltipColors.MUTED));

            tooltip.add(
                Component.translatable("tooltip." + XInTech.MODID + ".stored_fluid", name, value)
                    .withStyle(color)
            );
        } else {
            Component name = Component.translatable("tooltip." + XInTech.MODID + ".fluid_title")
                .withStyle(TooltipColors.MUTED);
            Component value = Component.empty()
                .append(Component.literal(AmountFormatter.format(0)).withStyle(TooltipColors.MUTED))
                .append(Component.literal(" / " + AmountFormatter.formatFluid(FluidContainerBlockEntity.CAPACITY)).withStyle(TooltipColors.MUTED));

            tooltip.add(
                Component.translatable("tooltip." + XInTech.MODID + ".stored_fluid", name, value)
                    .withStyle(TooltipColors.MUTED)
            );
        }
    }

    // Tooltip for fluid tank in GUI FluidContainerScreen
    public static void renderFluidTankTooltip(
            GuiGraphicsExtractor graphics,
            Font font,
            FluidStack fluid,
            int amount,
            int capacity,
            int mouseX,
            int mouseY
    ) {
        Component title;
        Component valueLine;

        if (!fluid.isEmpty() && amount > 0) {
            ChatFormatting color = TooltipColors.forFluid(fluid);
            title = fluid.getHoverName().copy().withStyle(color);
            valueLine = Component.empty()
                .append(Component.literal(AmountFormatter.format(amount)).withStyle(color))
                .append(Component.literal(" / " + AmountFormatter.formatFluid(capacity)).withStyle(TooltipColors.MUTED));
        } else {
            title = Component.translatable("tooltip." + XInTech.MODID + ".fluid_title")
                .withStyle(TooltipColors.MUTED);
            valueLine = Component.empty()
                .append(Component.literal(AmountFormatter.format(0)).withStyle(TooltipColors.MUTED))
                .append(Component.literal(" / " + AmountFormatter.formatFluid(capacity)).withStyle(TooltipColors.MUTED));
        }

        graphics.setComponentTooltipForNextFrame(font, List.of(title, valueLine), mouseX, mouseY);
    }
}
