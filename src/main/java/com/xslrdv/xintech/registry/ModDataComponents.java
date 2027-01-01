package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.disintegrator.DisintegratorEfficiency;
import com.xslrdv.xintech.item.disintegrator.DisintegratorMode;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.resources.Identifier;

import java.util.List;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, XInTech.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_ENERGY =
        DATA_COMPONENTS.registerComponentType("stored_energy", builder -> builder
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DisintegratorEfficiency>> EFFICIENCY =
        DATA_COMPONENTS.registerComponentType("efficiency", builder -> builder
            .persistent(DisintegratorEfficiency.CODEC)
            .networkSynchronized(DisintegratorEfficiency.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> MODULES =
        DATA_COMPONENTS.registerComponentType("modules", builder -> builder
            .persistent(ItemContainerContents.CODEC)
            .networkSynchronized(ItemContainerContents.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> FABRICATOR_INVENTORY =
        DATA_COMPONENTS.registerComponentType("fabricator_inventory", builder -> builder
            .persistent(ItemContainerContents.CODEC)
            .networkSynchronized(ItemContainerContents.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DisintegratorMode>> MODE =
        DATA_COMPONENTS.registerComponentType("mode", builder -> builder
            .persistent(DisintegratorMode.CODEC)
            .networkSynchronized(DisintegratorMode.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Identifier>>> DISABLED_MODULES =
        DATA_COMPONENTS.registerComponentType(
            "disabled_modules",
            builder -> builder
                    .persistent(Identifier.CODEC.listOf())
                    .networkSynchronized(Identifier.STREAM_CODEC.apply(ByteBufCodecs.list())));

   public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> CLUSTER_ITEM =
        DATA_COMPONENTS.registerComponentType("cluster_item", builder -> builder
            .persistent(ItemContainerContents.CODEC)
            .networkSynchronized(ItemContainerContents.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CLUSTER_COUNT =
        DATA_COMPONENTS.registerComponentType("cluster_count", builder -> builder
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> STORED_FLUID =
        DATA_COMPONENTS.registerComponentType("stored_fluid", builder -> builder
            .persistent(SimpleFluidContent.CODEC)
            .networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> FURNACE_GENERATOR_INVENTORY =
        DATA_COMPONENTS.registerComponentType("furnace_generator_inventory", builder -> builder
            .persistent(ItemContainerContents.CODEC)
            .networkSynchronized(ItemContainerContents.STREAM_CODEC));

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
    }
}
