package com.qwen.tooltipfix.mixin;

import com.qwen.tooltipfix.HealthBarRenderer;
import com.qwen.tooltipfix.TooltipFix;
import com.qwen.tooltipfix.TooltipFixConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    /**
     * 取消原版红心渲染，改用横向血量进度条。
     * 伤害吸收心保留为上方黄色进度条。
     */
    @Inject(method = "renderHealthBar", at = @At("HEAD"), cancellable = true)
    private void tooltipfix$renderHealthBar(DrawContext context, PlayerEntity player,
                                            int x, int y, int lines, int regeneratingHeartIndex,
                                            float maxHealth, int lastHealth, int health,
                                            int absorption, boolean blinking, CallbackInfo ci) {
        TooltipFixConfig cfg = TooltipFix.config();
        if (!cfg.enabled || !cfg.healthBarEnabled) {
            return;
        }

        HealthBarRenderer.render(context, x, y, health, maxHealth, absorption);
        ci.cancel();
    }
}
