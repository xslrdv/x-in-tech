package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, XInTech.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB =
            CREATIVE_MODE_TABS.register(XInTech.MODID + "_creative_tab", ModCreativeTabs::createMainTab);

    private static CreativeModeTab createMainTab() {
        return CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + XInTech.MODID + ".main"))
            .icon(() -> new ItemStack(ModItems.MICROCHIP.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.ENERGY_CELL.get());
                output.accept(ModItems.SYNTHESIS_CORE.get());
                output.accept(ModItems.FOCUSING_EMITTER.get());
                
                output.accept(ModItems.FABRICATOR.get());

                output.accept(ModItems.SILICON_WAFER.get());
                output.accept(ModItems.MICROCHIP.get());

                output.accept(ModItems.UPGRADE_BASE.get());
                output.accept(ModItems.ENERGY_UPGRADE.get());
                output.accept(ModItems.SPEED_UPGRADE.get());
                output.accept(ModItems.SOUND_UPGRADE.get());

                output.accept(ModItems.CERAMITE_INGOT.get());

                output.accept(ModItems.DISINTEGRATOR.get());
                output.accept(ModItems.ENERGY_SHIELD.get());

                output.accept(ModItems.MODULE_BASE.get());
                output.accept(ModItems.HOE_MODULE.get());
                output.accept(ModItems.SHEARS_MODULE.get());
                output.accept(ModItems.UTILITY_MODULE.get());
                output.accept(ModItems.SILK_TOUCH_MODULE.get());
                output.accept(ModItems.EFFICIENCY_MODULE.get());
                output.accept(ModItems.ENERGY_MODULE.get());
                output.accept(ModItems.ENERGY_SAVING_MODULE.get());
                output.accept(ModItems.DAMAGE_MODULE.get());
                output.accept(ModItems.ATTACK_SPEED_MODULE.get());
                output.accept(ModItems.SWEEP_MODULE.get());
                output.accept(ModItems.FORTUNE_MODULE.get());
                output.accept(ModItems.LOOTING_MODULE.get());
                output.accept(ModItems.THORNS_MODULE.get());

                output.accept(ModItems.REINFORCED_FRAME.get());

                output.accept(ModItems.ITEM_CONTAINER.get());
                output.accept(ModItems.ITEM_CLUSTER.get());
                output.accept(ModItems.FLUID_CONTAINER.get());
                output.accept(ModItems.ENERGY_CONTAINER.get());

                output.accept(ModItems.WRENCH.get());
                output.accept(ModItems.ITEM_TRANSPORTER.get());
                output.accept(ModItems.FLUID_TRANSPORTER.get());
                output.accept(ModItems.ENERGY_TRANSPORTER.get());

                output.accept(ModItems.FURNACE_GENERATOR.get());
            })
            .build();
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
