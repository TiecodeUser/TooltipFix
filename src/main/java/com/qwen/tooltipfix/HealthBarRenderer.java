package com.qwen.tooltipfix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** 将原版红心血量替换为红面黑边进度条，并在右侧显示血量数值。 */
public final class HealthBarRenderer {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 9;
    private static final int BORDER = 2;
    private static final int ROW_GAP = 10;
    private static final int COLOR_BORDER = 0xFF000000;
    private static final int COLOR_HEALTH = 0xFFFF1E1E;
    private static final int COLOR_ABSORPTION = 0xFFFFD84D;
    private static final int COLOR_TEXT = 0xFFFFFFFF;

    private HealthBarRenderer() {}

    public static void render(DrawContext context, int x, int y, int health,
                              float maxHealth, int absorption) {
        float capacity = Math.max(1.0F, maxHealth);
        drawBar(context, x, y, health, capacity, COLOR_HEALTH);

        // 伤害吸收（金心）保留为上方一条独立进度条，与血量使用同一比例尺。
        if (absorption > 0) {
            drawBar(context, x, y - ROW_GAP, absorption, capacity, COLOR_ABSORPTION);
        }

        String label = health >= 100 ? "99+" : Integer.toString(Math.max(0, health));
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        // 留 2px 间隙，避免 "99+" 与右侧饥饿值图标重叠。
        context.drawTextWithShadow(font, label, x + WIDTH + 2, y, COLOR_TEXT);
    }

    private static void drawBar(DrawContext context, int x, int y,
                                float value, float capacity, int color) {
        context.fill(x, y, x + WIDTH, y + HEIGHT, COLOR_BORDER);

        float ratio = Math.max(0.0F, Math.min(1.0F, value / capacity));
        int innerWidth = WIDTH - BORDER * 2;
        int fillWidth = Math.round(innerWidth * ratio);
        if (fillWidth > 0) {
            context.fill(x + BORDER, y + BORDER,
                    x + BORDER + fillWidth, y + HEIGHT - BORDER, color);
        }
    }
}
