package com.xslrdv.xintech.event;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.EnergyShieldItem;
import com.xslrdv.xintech.registry.ModItems;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = XInTech.MODID)
public class AnvilEvents {

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (!(left.getItem() instanceof EnergyShieldItem)) {
            return;
        }
        if (!right.is(ModItems.CERAMITE_INGOT.get())) {
            return;
        }
        if (left.getDamageValue() <= 0) {
            return;
        }

        ItemStack repaired = left.copy();
        repaired.setDamageValue(0);

        event.setOutput(repaired);
        event.setMaterialCost(1); // cost count of material for repair
        event.setXpCost(0); // exp cost
    }
}
