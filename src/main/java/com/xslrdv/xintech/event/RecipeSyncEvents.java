package com.xslrdv.xintech.event;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.registry.ModRecipes;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

@EventBusSubscriber(modid = XInTech.MODID)
public class RecipeSyncEvents {
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(ModRecipes.FABRICATOR_TYPE.get());
    }
}
