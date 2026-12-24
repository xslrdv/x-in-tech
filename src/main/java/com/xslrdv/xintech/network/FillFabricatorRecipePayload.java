package com.xslrdv.xintech.network;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.menu.FabricatorMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record FillFabricatorRecipePayload(Identifier recipeId, boolean shiftDown) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FillFabricatorRecipePayload> TYPE =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(XInTech.MODID, "fill_fabricator_recipe"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FillFabricatorRecipePayload> STREAM_CODEC =
        StreamCodec.composite(
            Identifier.STREAM_CODEC,
            recipe -> recipe.recipeId,
            ByteBufCodecs.BOOL,
            recipe -> recipe.shiftDown,
            (id, shift) -> new FillFabricatorRecipePayload(id, Boolean.TRUE.equals(shift))
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FillFabricatorRecipePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof FabricatorMenu menu) {
                menu.fillRecipeFromInventory(context.player(), payload.recipeId(), payload.shiftDown());
            }
        });
    }
}
