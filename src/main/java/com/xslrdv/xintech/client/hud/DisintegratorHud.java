package com.xslrdv.xintech.client.hud;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.disintegrator.DisintegratorEfficiency;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.item.disintegrator.DisintegratorMode;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class DisintegratorHud implements IHudBlock {

    @Override
    public List<HudLine> getLines(Player player) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof DisintegratorItem)) {
            return List.of();
        }

        DisintegratorMode mode = DisintegratorItem.getMode(stack);
        DisintegratorEfficiency efficiency = DisintegratorItem.getEfficiency(stack);

        return List.of(
            new HudLine(
                Component.translatable("tooltip." + XInTech.MODID + ".mode", mode.getDisplayName()),
                0xFFFFAA00 // orange (gold)
            ),
            new HudLine(
                Component.translatable("tooltip." + XInTech.MODID + ".efficiency", efficiency.getMultiplierDisplayName()),
                0xFF55FFFF // turquoise (diamond)
            )
        );
    }
}
