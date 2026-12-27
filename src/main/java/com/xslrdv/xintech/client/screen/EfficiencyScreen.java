package com.xslrdv.xintech.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.xslrdv.xintech.item.disintegrator.DisintegratorEfficiency;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import com.xslrdv.xintech.network.SetEfficiencyPayload;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;

public class EfficiencyScreen extends Screen {

    private static final int TEXT_RADIUS = 72;
    private static final int CENTER_HALF = 18;
    private static final double DEADZONE_SQ = 22.0 * 22.0;

    private static final int CURRENT_COLOR = 0xFFa1ffff;

    private static final long FADE_IN_MS = 150L;
    private static final int MAX_BG_ALPHA = 0xAA;
    private static final int LINE_COLOR = (CURRENT_COLOR & 0x00FFFFFF) | 0x88000000;

    private static final DisintegratorEfficiency[] VALUES = DisintegratorEfficiency.values();
    private static final float[] RAY_ANGLES_RAD = {
        (float) Math.toRadians(-135.0),
        (float) Math.toRadians(-45.0),
        (float) Math.toRadians(45.0),
        (float) Math.toRadians(135.0)
    };

    private final long openedAtMs;
    private final ItemStack stack;
    private final DisintegratorEfficiency initialEfficiency;
    private final KeyMapping holdKey;
    private final int installedModules;

    // Кэш данных, чтобы не аллоцировать объекты каждый кадр
    private final boolean[] unlockedCache = new boolean[VALUES.length];
    private final Component[] labelCache = new Component[VALUES.length];
    private int[] textWidths;
    private int maxDist;

    @Nullable
    private DisintegratorEfficiency hoveredEfficiency;

    public EfficiencyScreen(ItemStack stack, DisintegratorEfficiency currentEfficiency, KeyMapping holdKey) {
        super(Component.literal("Disintegrator Efficiency"));
        this.stack = stack;
        this.initialEfficiency = currentEfficiency;
        this.holdKey = holdKey;
        this.installedModules = DisintegratorItem.getEfficiencyModules(stack);
        this.hoveredEfficiency = currentEfficiency;
        this.openedAtMs = System.currentTimeMillis();

        for (int i = 0; i < VALUES.length; i++) {
            boolean unlocked = VALUES[i].getRequiredModules() <= this.installedModules;
            this.unlockedCache[i] = unlocked;
            this.labelCache[i] = unlocked
                    ? VALUES[i].getMultiplierDisplayName()
                    : Component.literal("🔒 ").append(VALUES[i].getMultiplierDisplayName());
        }
    }

    @Override
    protected void init() {
        super.init();
        this.maxDist = (int) Math.hypot(this.width, this.height);
        this.textWidths = new int[VALUES.length];
        for (int i = 0; i < VALUES.length; i++) {
            this.textWidths[i] = this.font.width(this.labelCache[i]);
        }
    }

    private boolean isEfficiencyUnlocked(DisintegratorEfficiency efficiency) {
        return this.unlockedCache[efficiency.ordinal()];
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private float getFadeProgress() {
        long elapsed = System.currentTimeMillis() - this.openedAtMs;
        if (elapsed >= FADE_IN_MS) return 1.0f;
        float t = Math.max(0.0f, elapsed / (float) FADE_IN_MS);
        return 1.0f - (1.0f - t) * (1.0f - t);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();

        int alpha = (int) (MAX_BG_ALPHA * getFadeProgress());
        guiGraphics.fill(0, 0, this.width, this.height, (alpha << 24));

        int cx = this.width / 2;
        int cy = this.height / 2;

        this.hoveredEfficiency = calculateHoveredEfficiency(cx, cy, mouseX, mouseY);

        for (float angleRad : RAY_ANGLES_RAD) {
            drawRay(guiGraphics, cx, cy, angleRad, this.maxDist, LINE_COLOR);
        }

        guiGraphics.fill(cx - CENTER_HALF, cy - CENTER_HALF, cx + CENTER_HALF, cy + CENTER_HALF, 0xEE18181D);
        renderBorder(guiGraphics, cx - CENTER_HALF, cy - CENTER_HALF, CENTER_HALF * 2, CENTER_HALF * 2, CURRENT_COLOR);

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(cx - 12, cy - 12);
        guiGraphics.pose().scale(1.5f, 1.5f);
        guiGraphics.item(this.stack, 0, 0);
        guiGraphics.pose().popMatrix();

        int halfLine = this.font.lineHeight / 2;
        for (int i = 0; i < VALUES.length; i++) {
            DisintegratorEfficiency efficiency = VALUES[i];
            int posX = cx;
            int posY = cy;
            switch (efficiency) {
                case SLOW   -> posY -= TEXT_RADIUS;
                case FAST   -> posX += TEXT_RADIUS;
                case OFF    -> posY += TEXT_RADIUS;
                case NORMAL -> posX -= TEXT_RADIUS;
            }

            boolean unlocked = this.unlockedCache[i];
            boolean isHovered = unlocked && (efficiency == this.hoveredEfficiency);
            boolean isCurrent = unlocked && (efficiency == this.initialEfficiency);

            int textColor = !unlocked ? 0xFF333333
                    : isHovered ? efficiency.getColor()
                    : isCurrent ? CURRENT_COLOR
                    : 0xFFAAAAAA;

            int textWidth = this.textWidths[i];
            int textX = posX - textWidth / 2;
            int textY = posY - halfLine;

            if (isHovered) {
                guiGraphics.fill(textX, textY + this.font.lineHeight + 2, textX + textWidth, textY + this.font.lineHeight + 4, efficiency.getColor());
            }

            guiGraphics.text(this.font, this.labelCache[i], textX, textY, textColor, true);
        }
    }

    @Nullable
    private DisintegratorEfficiency calculateHoveredEfficiency(int cx, int cy, int mouseX, int mouseY) {
        double dx = mouseX - cx;
        double dy = mouseY - cy;

        if ((dx * dx + dy * dy) < DEADZONE_SQ) {
            return null;
        }

        double angle = Math.toDegrees(Math.atan2(dy, dx));
        DisintegratorEfficiency candidate;

        if (angle >= -135 && angle < -45) {
            candidate = DisintegratorEfficiency.SLOW;
        } else if (angle >= -45 && angle < 45) {
            candidate = DisintegratorEfficiency.FAST;
        } else if (angle >= 45 && angle < 135) {
            candidate = DisintegratorEfficiency.OFF;
        } else {
            candidate = DisintegratorEfficiency.NORMAL;
        }

        return isEfficiencyUnlocked(candidate) ? candidate : null;
    }

    private void confirmAndClose() {
        if (this.hoveredEfficiency != null && isEfficiencyUnlocked(this.hoveredEfficiency) && this.hoveredEfficiency != this.initialEfficiency) {
            ClientPacketDistributor.sendToServer(new SetEfficiencyPayload(this.hoveredEfficiency));
        }
        this.onClose();
    }

    @Override
    public void tick() {
        super.tick();
        if (!InputConstants.isKeyDown(this.holdKey.getKey().getValue())) {
            confirmAndClose();
        }
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (this.holdKey.matches(event)) {
            confirmAndClose();
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (event.button() == 0) {
            confirmAndClose();
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    private static void renderBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private static void drawRay(GuiGraphicsExtractor g, int cx, int cy, float angleRad, int length, int color) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().rotate(angleRad);
        g.fill(CENTER_HALF, 0, length, 1, color);
        g.pose().popMatrix();
    }
}
