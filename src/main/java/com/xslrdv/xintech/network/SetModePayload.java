package com.xslrdv.xintech.network;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.item.disintegrator.DisintegratorMode;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetModePayload(DisintegratorMode mode) implements CustomPacketPayload {

    public static final Type<SetModePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(XInTech.MODID, "set_mode"));

    public static final StreamCodec<ByteBuf, SetModePayload> STREAM_CODEC = StreamCodec.composite(
            DisintegratorMode.STREAM_CODEC,
            payload -> payload.mode(),
            SetModePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetModePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            ItemStack main = player.getMainHandItem();
            if (main.getItem() instanceof DisintegratorItem) {
                DisintegratorItem.setMode(main, payload.mode());
                DisintegratorMode appliedMode = DisintegratorItem.getMode(main);
                player.sendOverlayMessage(
                        Component.translatable(
                                "tooltip." + XInTech.MODID + ".mode",
                                appliedMode.getDisplayName()
                        )
                );
            }
        });
    }
}
