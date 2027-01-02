package com.xslrdv.xintech.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.block.container.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.client.hud.ClientHud;
import com.xslrdv.xintech.client.renderer.FluidContainerBlockEntityRenderer;
import com.xslrdv.xintech.client.renderer.FluidContainerRenderState;
import com.xslrdv.xintech.client.renderer.FluidContainerSpecialRenderer;
import com.xslrdv.xintech.client.renderer.ItemClusterBlockEntityRenderer;
import com.xslrdv.xintech.client.renderer.ItemClusterRenderState;
import com.xslrdv.xintech.client.screen.EfficiencyScreen;
import com.xslrdv.xintech.client.screen.EnergyContainerScreen;
import com.xslrdv.xintech.client.screen.FabricatorScreen;
import com.xslrdv.xintech.client.screen.FluidContainerScreen;
import com.xslrdv.xintech.client.screen.FurnaceGeneratorScreen;
import com.xslrdv.xintech.client.screen.ItemClusterScreen;
import com.xslrdv.xintech.client.screen.ItemContainerScreen;
import com.xslrdv.xintech.client.screen.ModeScreen;
import com.xslrdv.xintech.client.screen.ModificationScreen;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.menu.EnergyContainerMenu;
import com.xslrdv.xintech.menu.FabricatorMenu;
import com.xslrdv.xintech.menu.FluidContainerMenu;
import com.xslrdv.xintech.menu.FurnaceGeneratorMenu;
import com.xslrdv.xintech.menu.ItemClusterMenu;
import com.xslrdv.xintech.menu.ItemContainerMenu;
import com.xslrdv.xintech.menu.ModificationMenu;
import com.xslrdv.xintech.network.OpenModificationPayload;
import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModMenus;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = XInTech.MODID, value = Dist.CLIENT)
public class ClientEvents {

    private static boolean wasModeKeyDown = false;
    private static boolean wasEfficiencyKeyDown = false;
    private static boolean wasModificationKeyDown = false;

    public static KeyMapping MODE_MENU_KEY;
    public static KeyMapping EFFICIENCY_MENU_KEY;
    public static KeyMapping MODIFICATION_MENU_KEY;

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
        Identifier.fromNamespaceAndPath(XInTech.MODID, "main")
    );

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            helper.register(
                ModMenus.FABRICATOR.getId(),
                (MenuScreens.ScreenConstructor<FabricatorMenu, FabricatorScreen>)
                    FabricatorScreen::new
            );
            helper.register(
                ModMenus.MODIFICATION.getId(),
                (MenuScreens.ScreenConstructor<ModificationMenu, ModificationScreen>)
                    ModificationScreen::new
            );
            helper.register(
                ModMenus.ITEM_CONTAINER.getId(),
                (MenuScreens.ScreenConstructor<ItemContainerMenu, ItemContainerScreen>)
                    ItemContainerScreen::new
            );
            helper.register(
                ModMenus.ITEM_CLUSTER.getId(),
                (MenuScreens.ScreenConstructor<ItemClusterMenu, ItemClusterScreen>)
                    ItemClusterScreen::new
            );
            helper.register(
                ModMenus.FLUID_CONTAINER.getId(),
                (MenuScreens.ScreenConstructor<FluidContainerMenu, FluidContainerScreen>)
                    FluidContainerScreen::new
            );
            helper.register(
                ModMenus.ENERGY_CONTAINER.getId(),
                (MenuScreens.ScreenConstructor<EnergyContainerMenu, EnergyContainerScreen>)
                    EnergyContainerScreen::new
            );
            helper.register(
                ModMenus.FURNACE_GENERATOR.getId(),
                (MenuScreens.ScreenConstructor<FurnaceGeneratorMenu, FurnaceGeneratorScreen>)
                    FurnaceGeneratorScreen::new
            );
        });

        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            BlockEntityRendererProvider<ItemClusterBlockEntity, ItemClusterRenderState> provider =
                ItemClusterBlockEntityRenderer::new;
            helper.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(ModBlockEntities.ITEM_CLUSTER.get()),
                provider
            );

            BlockEntityRendererProvider<FluidContainerBlockEntity, FluidContainerRenderState> fluidProvider =
                FluidContainerBlockEntityRenderer::new;
            helper.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(ModBlockEntities.FLUID_CONTAINER.get()),
                fluidProvider
            );
        });

        event.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, helper -> {
            helper.register(
                Identifier.fromNamespaceAndPath(XInTech.MODID, "fluid_container_fluid"),
                FluidContainerSpecialRenderer.Unbaked.MAP_CODEC
            );
        });
    }

    @SubscribeEvent
    public static void onGui(RegisterHudLayersEvent e) {
        e.registerAboveAll(
            Identifier.fromNamespaceAndPath(XInTech.MODID, "xintech_hud"),
            ClientHud::render
        );
    }

    @SubscribeEvent
    public static void onKeys(RegisterKeyMappingsEvent e) {
        e.registerCategory(CATEGORY);

        MODE_MENU_KEY = new KeyMapping("key." + XInTech.MODID + ".mode_menu", InputConstants.KEY_C, CATEGORY);
        e.register(MODE_MENU_KEY);

        EFFICIENCY_MENU_KEY = new KeyMapping("key." + XInTech.MODID + ".efficiency_menu", InputConstants.KEY_V, CATEGORY);
        e.register(EFFICIENCY_MENU_KEY);

        MODIFICATION_MENU_KEY = new KeyMapping("key." + XInTech.MODID + ".modification_menu", InputConstants.KEY_Z, CATEGORY);
        e.register(MODIFICATION_MENU_KEY);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (mc.gui.screen() != null) {
            wasModeKeyDown = MODE_MENU_KEY != null && MODE_MENU_KEY.isDown();
            wasEfficiencyKeyDown = EFFICIENCY_MENU_KEY != null && EFFICIENCY_MENU_KEY.isDown();
            wasModificationKeyDown = MODIFICATION_MENU_KEY != null && MODIFICATION_MENU_KEY.isDown();
            return;
        }

        if (MODE_MENU_KEY != null) {
            boolean isModeDown = MODE_MENU_KEY.isDown();
            if (isModeDown && !wasModeKeyDown) {
                ItemStack held = mc.player.getMainHandItem();
                if (held.getItem() instanceof DisintegratorItem) {
                    try (Zone _ = Profiler.get().zone(XInTech.MODID + ":openModeMenu")) {
                        mc.gui.setScreen(new ModeScreen(
                            held,
                            DisintegratorItem.getMode(held),
                            MODE_MENU_KEY
                        ));
                    }
                }
            }
            wasModeKeyDown = isModeDown;
        }

        if (EFFICIENCY_MENU_KEY != null) {
            boolean isEffDown = EFFICIENCY_MENU_KEY.isDown();
            if (isEffDown && !wasEfficiencyKeyDown) {
                ItemStack held = mc.player.getMainHandItem();
                if (held.getItem() instanceof DisintegratorItem) {
                    try (Zone _ = Profiler.get().zone(XInTech.MODID + ":openEfficiencyMenu")) {
                        mc.gui.setScreen(new EfficiencyScreen(
                            held,
                            DisintegratorItem.getEfficiency(held),
                            EFFICIENCY_MENU_KEY
                        ));
                    }
                }
            }
            wasEfficiencyKeyDown = isEffDown;
        }

        if (MODIFICATION_MENU_KEY != null) {
            boolean isModDown = MODIFICATION_MENU_KEY.isDown();
            if (isModDown && !wasModificationKeyDown) {
                ItemStack held = mc.player.getMainHandItem();
                if (ModificationMenu.isModifiableItem(held)) {
                    ClientPacketDistributor.sendToServer(new OpenModificationPayload());
                }
            }
            wasModificationKeyDown = isModDown;
        }
    }
}
