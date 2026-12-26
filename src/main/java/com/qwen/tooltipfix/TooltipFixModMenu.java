package com.qwen.tooltipfix;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;

/** ModMenu 软依赖：装了 ModMenu 时模组列表出现配置按钮，不装也不影响运行。 */
public final class TooltipFixModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> AutoConfig.getConfigScreen(TooltipFixConfig.class, parent).get();
    }
}
