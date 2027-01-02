package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.EnergyContainerBlockEntity;
import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.block.container.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.block.container.entity.ItemContainerBlockEntity;
import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.block.entity.FurnaceGeneratorBlockEntity;
import com.xslrdv.xintech.block.transporter.entity.EnergyTransporterBlockEntity;
import com.xslrdv.xintech.block.transporter.entity.FluidTransporterBlockEntity;
import com.xslrdv.xintech.block.transporter.entity.ItemTransporterBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, XInTech.MODID);

    public static final Supplier<BlockEntityType<FabricatorBlockEntity>> FABRICATOR =
        BLOCK_ENTITIES.register(
            "fabricator",
            () -> new BlockEntityType<>(
                FabricatorBlockEntity::new,
                ModBlocks.FABRICATOR.get()
            )
        );

    public static final Supplier<BlockEntityType<ItemContainerBlockEntity>> ITEM_CONTAINER =
        BLOCK_ENTITIES.register(
            "item_container",
            () -> new BlockEntityType<>(
                ItemContainerBlockEntity::new,
                ModBlocks.ITEM_CONTAINER.get()
            )
        );

    public static final Supplier<BlockEntityType<ItemClusterBlockEntity>> ITEM_CLUSTER =
        BLOCK_ENTITIES.register(
            "item_cluster",
            () -> new BlockEntityType<>(
                ItemClusterBlockEntity::new,
                ModBlocks.ITEM_CLUSTER.get()
            )
        );

    public static final Supplier<BlockEntityType<FluidContainerBlockEntity>> FLUID_CONTAINER =
        BLOCK_ENTITIES.register(
            "fluid_container",
            () -> new BlockEntityType<>(
                FluidContainerBlockEntity::new,
                ModBlocks.FLUID_CONTAINER.get()
            )
        );

    public static final Supplier<BlockEntityType<EnergyContainerBlockEntity>> ENERGY_CONTAINER =
        BLOCK_ENTITIES.register(
            "energy_container",
            () -> new BlockEntityType<>(
                EnergyContainerBlockEntity::new,
                ModBlocks.ENERGY_CONTAINER.get()
            )
        );

    public static final Supplier<BlockEntityType<ItemTransporterBlockEntity>> ITEM_TRANSPORTER =
        BLOCK_ENTITIES.register(
            "item_transporter",
            () -> new BlockEntityType<>(
                ItemTransporterBlockEntity::new,
                ModBlocks.ITEM_TRANSPORTER.get()
            )
        );

    public static final Supplier<BlockEntityType<FluidTransporterBlockEntity>> FLUID_TRANSPORTER =
        BLOCK_ENTITIES.register(
            "fluid_transporter",
            () -> new BlockEntityType<>(
                FluidTransporterBlockEntity::new,
                ModBlocks.FLUID_TRANSPORTER.get()
            )
        );

    public static final Supplier<BlockEntityType<EnergyTransporterBlockEntity>> ENERGY_TRANSPORTER =
        BLOCK_ENTITIES.register(
            "energy_transporter",
            () -> new BlockEntityType<>(
                EnergyTransporterBlockEntity::new,
                ModBlocks.ENERGY_TRANSPORTER.get()
            )
        );

    public static final Supplier<BlockEntityType<FurnaceGeneratorBlockEntity>> FURNACE_GENERATOR =
        BLOCK_ENTITIES.register(
            "furnace_generator",
            () -> new BlockEntityType<>(
                FurnaceGeneratorBlockEntity::new,
                ModBlocks.FURNACE_GENERATOR.get()
            )
        );

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
