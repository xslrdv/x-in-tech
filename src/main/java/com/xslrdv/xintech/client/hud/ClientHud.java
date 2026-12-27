package com.xslrdv.xintech.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class ClientHud {

    private static final List<IHudBlock> BLOCKS = List.of(
        new DisintegratorHud()
        // new DivingHelmetHud(),
        // new ArmorHud()
    );

    private static final float SCALE = 0.7f;
    private static final int MARGIN_LEFT = 3;
    private static final int MARGIN_BOTTOM = 3;
    private static final float LINE_GAP = 2.0f;
    private static final float BLOCK_GAP = 6.0f;

    public static void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        // Collect only active (non-empty) blocks
        List<List<HudLine>> activeBlocks = new ArrayList<>();
        for (IHudBlock block : BLOCKS) {
            List<HudLine> lines = block.getLines(player);
            if (!lines.isEmpty()) {
                activeBlocks.add(lines);
            }
        }
        if (activeBlocks.isEmpty()) return;

        Font font = mc.font;
        float scaledLineHeight = font.lineHeight * SCALE;
        float currentY = g.guiHeight() - MARGIN_BOTTOM;

        // Iterate from the end of the list so that the first block in BLOCKS ends up above the others
        for (int b = activeBlocks.size() - 1; b >= 0; b--) {
            List<HudLine> lines = activeBlocks.get(b);

            for (int i = lines.size() - 1; i >= 0; i--) {
                HudLine line = lines.get(i);
                currentY -= scaledLineHeight;
                drawScaledText(g, font, line.text(), MARGIN_LEFT, currentY, SCALE, line.color());

                if (i > 0) {
                    currentY -= LINE_GAP;
                }
            }

            if (b > 0) {
                currentY -= BLOCK_GAP;
            }
        }
    }

    private static void drawScaledText(GuiGraphicsExtractor g, Font font, Component text,
                                       float x, float y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, text, 0, 0, color, true);
        g.pose().popMatrix();
    }
}
