package com.xslrdv.xintech.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.xslrdv.xintech.item.disintegrator.DisintegratorMode;
import com.xslrdv.xintech.network.SetModePayload;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;

public class ModeScreen extends Screen {

    private static final int TEXT_RADIUS = 88;
    private static final int CENTER_HALF = 18;
    private static final double DEADZONE_SQ = 22.0 * 22.0;

    private static final int CURRENT_COLOR = 0xFFffc859;

    private static final long FADE_IN_MS = 150L;
    private static final int MAX_BG_ALPHA = 0xAA;
    private static final int LINE_COLOR = (CURRENT_COLOR & 0x00FFFFFF) | 0x88000000;

    private static final DisintegratorMode[] WHEEL_ORDER = {
        DisintegratorMode.DEFAULT,
        DisintegratorMode.UTILITY,
        DisintegratorMode.HOE,
        DisintegratorMode.SHEARS,
        DisintegratorMode.SILK_TOUCH
    };

    private static final double SECTOR_ANGLE = 360.0 / WHEEL_ORDER.length; // 72.0
    private static final double START_RAY_ANGLE = 90.0 - (SECTOR_ANGLE / 2.0); // 54.0

    private static final float[] RAY_ANGLES_RAD = new float[WHEEL_ORDER.length];
    private static final int[] OFFSET_X = new int[WHEEL_ORDER.length];
    private static final int[] OFFSET_Y = new int[WHEEL_ORDER.length];

    static {
        for (int i = 0; i < WHEEL_ORDER.length; i++) {
            RAY_ANGLES_RAD[i] = (float) Math.toRadians(START_RAY_ANGLE + (i * SECTOR_ANGLE));
            double centerRad = Math.toRadians(90.0 + (i * SECTOR_ANGLE));
            OFFSET_X[i] = (int) Math.round(Math.cos(centerRad) * TEXT_RADIUS);
            OFFSET_Y[i] = (int) Math.round(Math.sin(centerRad) * TEXT_RADIUS);
        }
    }

    private final long openedAtMs;
    private final ItemStack stack;
    private final DisintegratorMode initialMode;
    private final KeyMapping holdKey;

    private final boolean[] unlockedCache = new boolean[WHEEL_ORDER.length];
    private final Component[] labelCache = new Component[WHEEL_ORDER.length];
    private int[] textWidths;
    private int maxDist;

    @Nullable
    private DisintegratorMode hoveredMode;

    public ModeScreen(ItemStack stack, DisintegratorMode currentMode, KeyMapping holdKey) {
        super(Component.literal("Disintegrator Mode"));
        this.stack = stack;
        this.initialMode = currentMode;
        this.holdKey = holdKey;
        this.hoveredMode = currentMode;
        this.openedAtMs = System.currentTimeMillis();

        for (int i = 0; i < WHEEL_ORDER.length; i++) {
            boolean unlocked = WHEEL_ORDER[i].isUnlocked(stack);
            this.unlockedCache[i] = unlocked;
            this.labelCache[i] = unlocked
                    ? WHEEL_ORDER[i].getDisplayName()
                    : Component.literal("🔒 ").append(WHEEL_ORDER[i].getDisplayName());
        }
    }

    @Override
    protected void init() {
        super.init();
        this.maxDist = (int) Math.hypot(this.width, this.height);
        this.textWidths = new int[WHEEL_ORDER.length];
        for (int i = 0; i < WHEEL_ORDER.length; i++) {
            this.textWidths[i] = this.font.width(this.labelCache[i]);
        }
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

        this.hoveredMode = calculateHoveredMode(cx, cy, mouseX, mouseY);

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
        for (int i = 0; i < WHEEL_ORDER.length; i++) {
            DisintegratorMode mode = WHEEL_ORDER[i];
            boolean unlocked = this.unlockedCache[i];
            boolean isHovered = unlocked && (mode == this.hoveredMode);
            boolean isCurrent = unlocked && (mode == this.initialMode);

            int textColor = !unlocked ? 0xFF333333
                    : isHovered ? mode.getColor()
                    : isCurrent ? CURRENT_COLOR
                    : 0xFFAAAAAA;

            int textWidth = this.textWidths[i];
            int textX = (cx + OFFSET_X[i]) - textWidth / 2;
            int textY = (cy + OFFSET_Y[i]) - halfLine;

            if (isHovered) {
                guiGraphics.fill(textX, textY + this.font.lineHeight + 2, textX + textWidth, textY + this.font.lineHeight + 4, mode.getColor());
            }

            guiGraphics.text(this.font, this.labelCache[i], textX, textY, textColor, true);
        }
    }

    @Nullable
    private DisintegratorMode calculateHoveredMode(int cx, int cy, int mouseX, int mouseY) {
        double dx = mouseX - cx;
        double dy = mouseY - cy;

        if ((dx * dx + dy * dy) < DEADZONE_SQ) {
            return null;
        }

        double angle = Math.toDegrees(Math.atan2(dy, dx));
        double shifted = (angle - START_RAY_ANGLE) % 360.0;
        if (shifted < 0) {
            shifted += 360.0;
        }

        int sectorIndex = Math.min(WHEEL_ORDER.length - 1, (int) (shifted / SECTOR_ANGLE));
        return this.unlockedCache[sectorIndex] ? WHEEL_ORDER[sectorIndex] : null;
    }

    private void confirmAndClose() {
        if (this.hoveredMode != null && this.hoveredMode != this.initialMode) {
            ClientPacketDistributor.sendToServer(new SetModePayload(this.hoveredMode));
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
