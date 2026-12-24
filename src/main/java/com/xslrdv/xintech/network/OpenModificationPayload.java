package com.xslrdv.xintech.network;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.ModificationMenu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenModificationPayload() implements CustomPacketPayload {
    public static final Type<OpenModificationPayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(XInTech.MODID, "open_modification"));

    public static final StreamCodec<FriendlyByteBuf, OpenModificationPayload> STREAM_CODEC =
        StreamCodec.unit(new OpenModificationPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenModificationPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                int selectedSlot = serverPlayer.getInventory().getSelectedSlot();
                ItemStack held = serverPlayer.getMainHandItem();
                if (!ModificationMenu.isModifiableItem(held)) {
                    return;
                }

                Component title = Component.translatable(
                    "container." + XInTech.MODID + ".modification",
                    held.getHoverName()
                );

                serverPlayer.openMenu(
                    new SimpleMenuProvider(
                        (containerId, playerInv, p) -> new ModificationMenu(containerId, playerInv, selectedSlot),
                        title
                    )
                );
            }
        });
    }
}
