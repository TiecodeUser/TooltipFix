package com.qwen.tooltipfix;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TooltipFix implements ClientModInitializer {
    public static final String MOD_ID = "tooltipfix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding openConfigKey;

    public static TooltipFixConfig config() {
        return AutoConfig.getConfigHolder(TooltipFixConfig.class).getConfig();
    }

    @Override
    public void onInitializeClient() {
        AutoConfig.register(TooltipFixConfig.class, GsonConfigSerializer::new);

        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.tooltipfix.open_config",
                InputUtil.Type.KEYSYM,
                InputUtil.UNKNOWN_KEY.getCode(),
                "key.categories.tooltipfix"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfigKey.wasPressed()) {
                client.setScreen(AutoConfig.getConfigScreen(TooltipFixConfig.class, client.currentScreen).get());
            }
        });

        LOGGER.info("[TooltipFix] 已加载：长物品描述折叠/滚动 + 缓存优化（Cloth Config 游戏内配置）");
    }
}
