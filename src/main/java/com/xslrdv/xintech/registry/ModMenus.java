package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.EnergyContainerMenu;
import com.xslrdv.xintech.menu.FabricatorMenu;
import com.xslrdv.xintech.menu.FluidContainerMenu;
import com.xslrdv.xintech.menu.FurnaceGeneratorMenu;
import com.xslrdv.xintech.menu.ItemClusterMenu;
import com.xslrdv.xintech.menu.ItemContainerMenu;
import com.xslrdv.xintech.menu.ModificationMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, XInTech.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<FabricatorMenu>> FABRICATOR = 
        MENUS.register("fabricator", () -> IMenuTypeExtension.create(FabricatorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ModificationMenu>> MODIFICATION =
        MENUS.register("modification", () -> IMenuTypeExtension.create(ModificationMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ItemContainerMenu>> ITEM_CONTAINER =
        MENUS.register("item_container", () -> IMenuTypeExtension.create(ItemContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ItemClusterMenu>> ITEM_CLUSTER =
        MENUS.register("item_cluster", () -> IMenuTypeExtension.create(ItemClusterMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidContainerMenu>> FLUID_CONTAINER =
        MENUS.register("fluid_container", () -> IMenuTypeExtension.create(FluidContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<EnergyContainerMenu>> ENERGY_CONTAINER =
        MENUS.register("energy_container", () -> IMenuTypeExtension.create(EnergyContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FurnaceGeneratorMenu>> FURNACE_GENERATOR =
        MENUS.register("furnace_generator", () -> IMenuTypeExtension.create(FurnaceGeneratorMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
