package com.xslrdv.xintech.network;

import com.xslrdv.xintech.XInTech;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = XInTech.MODID)
public class ModNetworking {

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
            SetEfficiencyPayload.TYPE,
            SetEfficiencyPayload.STREAM_CODEC,
            SetEfficiencyPayload::handle
        );

        registrar.playToServer(
            SetModePayload.TYPE,
            SetModePayload.STREAM_CODEC,
            SetModePayload::handle
        );
        
        registrar.playToServer(
            FillFabricatorRecipePayload.TYPE,
            FillFabricatorRecipePayload.STREAM_CODEC,
            FillFabricatorRecipePayload::handle
        );

        registrar.playToServer(
            OpenModificationPayload.TYPE,
            OpenModificationPayload.STREAM_CODEC,
            OpenModificationPayload::handle
        );
    }
}
