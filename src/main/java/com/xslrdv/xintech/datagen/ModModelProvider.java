package com.xslrdv.xintech.datagen;

import com.xslrdv.xintech.registry.ModBlocks;
import com.xslrdv.xintech.registry.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Set;
import java.util.stream.Stream;

public class ModModelProvider extends ModelProvider {

    public ModModelProvider(PackOutput output) {
        super(output);
    }

    private static final Set<Item> CUSTOM_MODEL_ITEMS = Set.of(
        ModItems.FABRICATOR.get(),
        ModItems.DISINTEGRATOR.get(),
        ModItems.ENERGY_SHIELD.get(),
        ModItems.ITEM_CONTAINER.get(),
        ModItems.ITEM_CLUSTER.get(),
        ModItems.FLUID_CONTAINER.get(),
        ModItems.ENERGY_CONTAINER.get(),
        ModItems.ITEM_TRANSPORTER.get(),
        ModItems.FLUID_TRANSPORTER.get(),
        ModItems.ENERGY_TRANSPORTER.get(),
        ModItems.FURNACE_GENERATOR.get()
    );

    private static final Set<Holder<Block>> CUSTOM_MODEL_BLOCKS = Set.of(
        ModBlocks.FABRICATOR,
        ModBlocks.ITEM_CONTAINER,
        ModBlocks.ITEM_CLUSTER,
        ModBlocks.FLUID_CONTAINER,
        ModBlocks.ENERGY_CONTAINER,
        ModBlocks.ITEM_TRANSPORTER,
        ModBlocks.FLUID_TRANSPORTER,
        ModBlocks.ENERGY_TRANSPORTER,
        ModBlocks.FURNACE_GENERATOR
    );

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blockModels.createTrivialCube(ModBlocks.REINFORCED_FRAME.get()); // cube_all

        for (DeferredHolder<Item, ? extends Item> entry : ModItems.ITEMS.getEntries()) {
            Item item = entry.get();
            if (item instanceof BlockItem || CUSTOM_MODEL_ITEMS.contains(item)) {
                continue;
            }
            if (item == ModItems.WRENCH.get()) {
                itemModels.generateFlatItem(item, ModelTemplates.FLAT_HANDHELD_ITEM);
            } else {
                itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
            }
        }
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream()
            .filter(holder -> !CUSTOM_MODEL_BLOCKS.contains(holder));
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return ModItems.ITEMS.getEntries().stream()
            .filter(holder -> !CUSTOM_MODEL_ITEMS.contains(holder.get()));
    }
}
