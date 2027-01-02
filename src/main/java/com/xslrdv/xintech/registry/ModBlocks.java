package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.FabricatorBlock;
import com.xslrdv.xintech.block.FurnaceGeneratorBlock;
import com.xslrdv.xintech.block.container.EnergyContainerBlock;
import com.xslrdv.xintech.block.container.FluidContainerBlock;
import com.xslrdv.xintech.block.container.ItemClusterBlock;
import com.xslrdv.xintech.block.container.ItemContainerBlock;
import com.xslrdv.xintech.block.transporter.EnergyTransporterBlock;
import com.xslrdv.xintech.block.transporter.FluidTransporterBlock;
import com.xslrdv.xintech.block.transporter.ItemTransporterBlock;

import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(XInTech.MODID);

    public static final DeferredBlock<Block> FABRICATOR = 
        BLOCKS.registerBlock(
            "fabricator",
            props -> new FabricatorBlock(props
                .strength(3.5F, 6.0F)
                .sound(BlockSoundSets.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<Block> REINFORCED_FRAME = 
        BLOCKS.registerSimpleBlock(
            "reinforced_frame",
            () -> BlockBehaviour.Properties.of()
                .strength(3.5F, 6.0F)
                .sound(BlockSoundSets.IRON)
        );

    public static final DeferredBlock<Block> ITEM_CONTAINER = 
        BLOCKS.registerBlock(
            "item_container",
            props -> new ItemContainerBlock(props
                .strength(3.5F, 6.0F)
                .sound(BlockSoundSets.IRON))
        );

    public static final DeferredBlock<Block> ITEM_CLUSTER =
        BLOCKS.registerBlock(
            "item_cluster",
            props -> new ItemClusterBlock(props
                .strength(3.5F, 6.0F)
                .sound(BlockSoundSets.IRON))
        );

    public static final DeferredBlock<Block> FLUID_CONTAINER =
        BLOCKS.registerBlock(
            "fluid_container",
            props -> new FluidContainerBlock(props
                .strength(3.5F, 6.0F)
                .sound(BlockSoundSets.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<Block> ENERGY_CONTAINER =
        BLOCKS.registerBlock(
            "energy_container",
            props -> new EnergyContainerBlock(props
                .strength(3.5F, 6.0F)
                .sound(BlockSoundSets.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<Block> ITEM_TRANSPORTER =
        BLOCKS.registerBlock(
            "item_transporter",
            props -> new ItemTransporterBlock(props
                .strength(3F, 5.0F)
                .sound(BlockSoundSets.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<Block> FLUID_TRANSPORTER =
        BLOCKS.registerBlock(
            "fluid_transporter",
            props -> new FluidTransporterBlock(props
                .strength(3F, 5.0F)
                .sound(BlockSoundSets.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<Block> ENERGY_TRANSPORTER =
        BLOCKS.registerBlock(
            "energy_transporter",
            props -> new EnergyTransporterBlock(props
                .strength(3F, 5.0F)
                .sound(BlockSoundSets.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<Block> FURNACE_GENERATOR = 
        BLOCKS.registerBlock(
            "furnace_generator",
            props -> new FurnaceGeneratorBlock(props
                .strength(3.5F, 6.0F)
                .sound(BlockSoundSets.IRON)
                .noOcclusion())
        );

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
