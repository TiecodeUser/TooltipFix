package com.qwen.tooltipfix;

import java.util.Objects;

/** 当前正在显示的超长 tooltip 的滚动状态（客户端渲染线程访问）。 */
public final class TooltipScrollState {
    public static int offset = 0;
    /** 可滚动的正文行数（不含固定的物品名行） */
    public static int total = 0;
    /** 正文可视行数 */
    public static int shown = 0;
    public static long lastRenderNanos = 0L;
    private static Object lastKey = null;

    private TooltipScrollState() {}

    /** 悬停物品变化时重置滚动位置 */
    public static void onTooltipKey(Object key) {
        if (!Objects.equals(key, lastKey)) {
            offset = 0;
            lastKey = key;
        }
    }

    /** 最近一帧内是否正在显示可滚动的 tooltip */
    public static boolean active() {
        return total > shown && shown > 0
                && System.nanoTime() - lastRenderNanos < 250_000_000L;
    }

    public static void clear() {
        total = 0;
        shown = 0;
    }

    public static void scroll(int delta) {
        int max = Math.max(0, total - shown);
        offset = Math.max(0, Math.min(max, offset + delta));
    }
}
