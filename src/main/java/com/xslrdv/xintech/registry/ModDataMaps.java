package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.datamap.FurnaceGeneratorFuelData;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public class ModDataMaps {
    public static final DataMapType<Item, FurnaceGeneratorFuelData> FURNACE_GENERATOR_FUEL = DataMapType.builder(
            Identifier.fromNamespaceAndPath(XInTech.MODID, "furnace_generator_fuel"),
            Registries.ITEM,
            FurnaceGeneratorFuelData.CODEC
        )
        .synced(FurnaceGeneratorFuelData.CODEC, false)
        .build();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModDataMaps::registerDataMaps);
    }

    private static void registerDataMaps(RegisterDataMapTypesEvent event) {
        event.register(FURNACE_GENERATOR_FUEL);
    }
}
