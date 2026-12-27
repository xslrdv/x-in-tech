package com.xslrdv.xintech.client.hud;

import net.minecraft.world.entity.player.Player;
import java.util.List;

public interface IHudBlock {
    List<HudLine> getLines(Player player);
}
