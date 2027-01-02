package com.xslrdv.xintech.client.tooltip;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.ModuleItem;
import com.xslrdv.xintech.item.UpgradeItem;
import com.xslrdv.xintech.registry.ModItems;

import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = XInTech.MODID, value = Dist.CLIENT)
public final class ClientTooltipEvents {

    private ClientTooltipEvents() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (stack.is(ModItems.ENERGY_CELL.get())) {
            EnergyCellTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.FABRICATOR.get())) {
            FabricatorTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.DISINTEGRATOR.get())) {
            DisintegratorTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.ENERGY_SHIELD.get())) {
            EnergyShieldTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.getItem() instanceof UpgradeItem) {
            UpgradeTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.getItem() instanceof ModuleItem) {
            ModuleTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.ITEM_CONTAINER.get())) {
            ItemContainerTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.ITEM_CLUSTER.get())) {
            ItemClusterTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.FLUID_CONTAINER.get())) {
            FluidContainerTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.ENERGY_CONTAINER.get())) {
            EnergyContainerTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.WRENCH.get())) {
            WrenchTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.ITEM_TRANSPORTER.get())) {
            ItemTransporterTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.FLUID_TRANSPORTER.get())) {
            FluidTransporterTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.ENERGY_TRANSPORTER.get())) {
            EnergyTransporterTooltip.addItemTooltip(stack, event.getToolTip());
        }
        else if (stack.is(ModItems.FURNACE_GENERATOR.get())) {
            FurnaceGeneratorTooltip.addItemTooltip(stack, event.getToolTip());
        }
    }
}
