package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.EnergyCellItem;
import com.xslrdv.xintech.item.EnergyContainerItem;
import com.xslrdv.xintech.item.ModuleItem;
import com.xslrdv.xintech.item.FabricatorItem;
import com.xslrdv.xintech.item.FluidContainerItem;
import com.xslrdv.xintech.item.FurnaceGeneratorItem;
import com.xslrdv.xintech.item.ItemClusterItem;
import com.xslrdv.xintech.item.UpgradeItem;
import com.xslrdv.xintech.item.WrenchItem;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.item.EnergyShieldItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(XInTech.MODID);

    public static final DeferredItem<Item> ENERGY_CELL = ITEMS.registerItem("energy_cell", EnergyCellItem::new);
    public static final DeferredItem<Item> SYNTHESIS_CORE = ITEMS.registerSimpleItem("synthesis_core");
    public static final DeferredItem<Item> FOCUSING_EMITTER = ITEMS.registerSimpleItem("focusing_emitter");

    public static final DeferredItem<FabricatorItem> FABRICATOR =
        ITEMS.registerItem(
            "fabricator",
            props -> new FabricatorItem(ModBlocks.FABRICATOR.get(), props)
        );

    public static final DeferredItem<Item> SILICON_WAFER = ITEMS.registerSimpleItem("silicon_wafer");
    public static final DeferredItem<Item> MICROCHIP = ITEMS.registerSimpleItem("microchip");
    public static final DeferredItem<Item> MODULE_BASE = ITEMS.registerSimpleItem("module_base");
    public static final DeferredItem<Item> UPGRADE_BASE = ITEMS.registerSimpleItem("upgrade_base");

    public static final DeferredItem<UpgradeItem> ENERGY_UPGRADE = 
        ITEMS.registerItem(
            "energy_upgrade",
            props -> new UpgradeItem(props, 4, FABRICATOR)
        );
    public static final DeferredItem<UpgradeItem> SPEED_UPGRADE = 
        ITEMS.registerItem(
            "speed_upgrade",
            props -> new UpgradeItem(props, 4, FABRICATOR)
        );
    public static final DeferredItem<UpgradeItem> SOUND_UPGRADE = 
        ITEMS.registerItem(
            "sound_upgrade",
            props -> new UpgradeItem(props, 1, FABRICATOR)
        );

    public static final DeferredItem<Item> CERAMITE_INGOT = ITEMS.registerSimpleItem("ceramite_ingot");

    public static final DeferredItem<Item> DISINTEGRATOR = ITEMS.registerItem("disintegrator", DisintegratorItem::new);
    public static final DeferredItem<EnergyShieldItem> ENERGY_SHIELD = ITEMS.registerItem("energy_shield", EnergyShieldItem::new);
    

    //#region Modules
    public static final DeferredItem<ModuleItem> HOE_MODULE =
        ITEMS.registerItem("hoe_module", props -> new ModuleItem(props, 1, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> SHEARS_MODULE =
        ITEMS.registerItem("shears_module", props -> new ModuleItem(props, 1, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> UTILITY_MODULE =
        ITEMS.registerItem("utility_module", props -> new ModuleItem(props, 1, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> SILK_TOUCH_MODULE =
        ITEMS.registerItem("silk_touch_module", props -> new ModuleItem(props, 1, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> EFFICIENCY_MODULE =
        ITEMS.registerItem("efficiency_module",
            props -> new ModuleItem(
                props.stacksTo(DisintegratorItem.MAX_EFFICIENCY_MODULES),
                DisintegratorItem.MAX_EFFICIENCY_MODULES,
                DISINTEGRATOR
            ));

    public static final DeferredItem<ModuleItem> ENERGY_MODULE =
        ITEMS.registerItem("energy_module",
            props -> new ModuleItem(props, DisintegratorItem.MAX_ENERGY_MODULES, DISINTEGRATOR, ENERGY_SHIELD));

    public static final DeferredItem<ModuleItem> ENERGY_SAVING_MODULE =
        ITEMS.registerItem("energy_saving_module",
            props -> new ModuleItem(props, DisintegratorItem.MAX_ENERGY_SAVING_MODULES, DISINTEGRATOR, ENERGY_SHIELD));

    public static final DeferredItem<ModuleItem> FORTUNE_MODULE =
        ITEMS.registerItem("fortune_module",
            props -> new ModuleItem(props, DisintegratorItem.MAX_FORTUNE_MODULES, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> LOOTING_MODULE =
        ITEMS.registerItem("looting_module",
            props -> new ModuleItem(props, DisintegratorItem.MAX_LOOTING_MODULES, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> DAMAGE_MODULE =
        ITEMS.registerItem("damage_module",
            props -> new ModuleItem(props, DisintegratorItem.MAX_DAMAGE_MODULES, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> ATTACK_SPEED_MODULE =
        ITEMS.registerItem("attack_speed_module",
            props -> new ModuleItem(props, DisintegratorItem.MAX_ATTACK_SPEED_MODULES, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> SWEEP_MODULE =
        ITEMS.registerItem("sweep_module", props -> new ModuleItem(props, 1, DISINTEGRATOR));

    public static final DeferredItem<ModuleItem> THORNS_MODULE =
        ITEMS.registerItem(
            "thorns_module",
            props -> new ModuleItem(props, 2, ENERGY_SHIELD)
        );
    //#endregion

    public static final DeferredItem<BlockItem> REINFORCED_FRAME =
        ITEMS.registerSimpleBlockItem(
            "reinforced_frame",
            ModBlocks.REINFORCED_FRAME
        );

    public static final DeferredItem<BlockItem> ITEM_CONTAINER =
        ITEMS.registerSimpleBlockItem(
            "item_container",
            ModBlocks.ITEM_CONTAINER
        );

    public static final DeferredItem<ItemClusterItem> ITEM_CLUSTER =
        ITEMS.registerItem(
            "item_cluster",
            props -> new ItemClusterItem(ModBlocks.ITEM_CLUSTER.get(), props)
        );

    public static final DeferredItem<FluidContainerItem> FLUID_CONTAINER =
        ITEMS.registerItem(
            "fluid_container",
            props -> new FluidContainerItem(ModBlocks.FLUID_CONTAINER.get(), props)
        );

    public static final DeferredItem<EnergyContainerItem> ENERGY_CONTAINER =
        ITEMS.registerItem(
            "energy_container",
            props -> new EnergyContainerItem(ModBlocks.ENERGY_CONTAINER.get(), props)
        );

    public static final DeferredItem<Item> WRENCH = ITEMS.registerItem("wrench", WrenchItem::new);

    public static final DeferredItem<BlockItem> ITEM_TRANSPORTER =
        ITEMS.registerSimpleBlockItem(
            "item_transporter",
            ModBlocks.ITEM_TRANSPORTER
        );

    public static final DeferredItem<BlockItem> FLUID_TRANSPORTER =
        ITEMS.registerSimpleBlockItem(
            "fluid_transporter",
            ModBlocks.FLUID_TRANSPORTER
        );

    public static final DeferredItem<BlockItem> ENERGY_TRANSPORTER =
        ITEMS.registerSimpleBlockItem(
            "energy_transporter",
            ModBlocks.ENERGY_TRANSPORTER
        );

    public static final DeferredItem<FurnaceGeneratorItem> FURNACE_GENERATOR =
        ITEMS.registerItem(
            "furnace_generator",
            props -> new FurnaceGeneratorItem(ModBlocks.FURNACE_GENERATOR.get(), props)
        );

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
