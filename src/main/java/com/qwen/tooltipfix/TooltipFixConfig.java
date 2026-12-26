package com.qwen.tooltipfix;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

/**
 * 配置项与旧版 tooltipfix.json 字段完全一致，旧配置可直接沿用。
 * 通过 Cloth Config AutoConfig 在游戏内编辑，保存后立即生效。
 */
@Config(name = "tooltipfix")
public final class TooltipFixConfig implements ConfigData {

    @ConfigEntry.Category("display")
    public boolean enabled = true;

    @ConfigEntry.Category("display")
    public boolean healthBarEnabled = true;

    @ConfigEntry.Category("display")
    @ConfigEntry.BoundedDiscrete(min = 4, max = 60)
    public int maxVisibleLines = 20;

    @ConfigEntry.Category("display")
    public boolean wrapEnabled = true;

    @ConfigEntry.Category("display")
    @ConfigEntry.BoundedDiscrete(min = 80, max = 600)
    public int maxLineWidth = 260;

    @ConfigEntry.Category("performance")
    public boolean cacheEnabled = true;

    @ConfigEntry.Category("performance")
    @ConfigEntry.BoundedDiscrete(min = 0, max = 10000)
    public int cacheTtlMillis = 1000;

    @ConfigEntry.Category("performance")
    @ConfigEntry.BoundedDiscrete(min = 16, max = 1024)
    public int cacheMaxEntries = 256;

    @ConfigEntry.Category("performance")
    @ConfigEntry.BoundedDiscrete(min = 100, max = 16384)
    public int hardLineCap = 4096;

    @Override
    public void validatePostLoad() throws ValidationException {
        if (maxVisibleLines < 4) maxVisibleLines = 4;
        if (maxLineWidth < 80) maxLineWidth = 80;
        if (cacheTtlMillis < 0) cacheTtlMillis = 0;
        if (cacheMaxEntries < 16) cacheMaxEntries = 16;
        if (hardLineCap < 100) hardLineCap = 100;
    }
}
