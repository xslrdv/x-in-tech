package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.block.entity.FurnaceGeneratorBlockEntity;
import com.xslrdv.xintech.block.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.block.entity.ItemContainerBlockEntity;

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
