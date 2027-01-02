package com.xslrdv.xintech.client.renderer;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

public class ItemClusterRenderState extends BlockEntityRenderState {
    public final ItemStackRenderState itemState = new ItemStackRenderState();
    public int storedCount = 0;
    public Direction facing = Direction.NORTH;
    public String formattedCount = "";
    public boolean isBlock;
}
