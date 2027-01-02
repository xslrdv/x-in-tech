package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.block.container.entity.EnergyContainerBlockEntity;
import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.item.EnergyCellItem;
import com.xslrdv.xintech.item.EnergyShieldItem;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.item.FabricatorItem;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

public class ModCapabilities {

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
            Capabilities.Energy.ITEM,
            (stack, access) -> {
                if (!(stack.getItem() instanceof EnergyCellItem cell)) {
                    return null;
                }
                return new ItemAccessEnergyHandler(
                    access,
                    ModDataComponents.STORED_ENERGY.get(),
                    cell.getCapacity(),
                    cell.getMaxInsert(),
                    cell.getMaxExtract()
                );
            },
            ModItems.ENERGY_CELL.get()
        );

        event.registerItem(
            Capabilities.Energy.ITEM,
            (stack, access) -> new ItemAccessEnergyHandler(
                access,
                ModDataComponents.STORED_ENERGY.get(),
                EnergyContainerBlockEntity.CAPACITY,
                EnergyContainerBlockEntity.TRANSFER_RATE,
                EnergyContainerBlockEntity.TRANSFER_RATE
            ),
            ModItems.ENERGY_CONTAINER.get()
        );

        event.registerItem(
            Capabilities.Energy.ITEM,
            (stack, access) -> new ItemAccessEnergyHandler(
                access,
                ModDataComponents.STORED_ENERGY.get(),
                FabricatorItem.getCapacity(stack),
                FabricatorBlockEntity.MAX_INSERT,
                0 // charge only
            ),
            ModItems.FABRICATOR.get()
        );

        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.FABRICATOR.get(),
            (blockEntity, side) -> blockEntity.getEnergyStorage()
        );

        event.registerItem(
            Capabilities.Energy.ITEM,
            (stack, access) -> new ItemAccessEnergyHandler(
                access,
                ModDataComponents.STORED_ENERGY.get(),
                DisintegratorItem.getCapacity(stack),
                DisintegratorItem.MAX_RECEIVE,
                0
            ),
            ModItems.DISINTEGRATOR.get()
        );

        event.registerItem(
            Capabilities.Energy.ITEM,
            (stack, access) -> new ItemAccessEnergyHandler(
                access,
                ModDataComponents.STORED_ENERGY.get(),
                EnergyShieldItem.getCapacity(stack),
                EnergyShieldItem.MAX_RECEIVE,
                0
            ),
            ModItems.ENERGY_SHIELD.get()
        );

        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.ITEM_CONTAINER.get(),
            (be, side) -> VanillaContainerWrapper.of(be.getContainer())
        );

        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.ITEM_CLUSTER.get(),
            (be, side) -> be.getItemHandler()
        );

        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.FLUID_CONTAINER.get(),
            (be, side) -> be.getFluidHandlerForSide(side)
        );

        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.ENERGY_CONTAINER.get(),
            (be, side) -> be.getEnergyHandlerForSide(side)
        );

        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.FURNACE_GENERATOR.get(),
            (be, side) -> be.getEnergyHandlerForSide(side)
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.FURNACE_GENERATOR.get(),
            (be, side) -> be.getItemCapHandler(side)
        );
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModCapabilities::registerCapabilities);
    }
}
