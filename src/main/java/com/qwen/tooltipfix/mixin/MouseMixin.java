package com.qwen.tooltipfix.mixin;

import com.qwen.tooltipfix.TooltipScrollState;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void tooltipfix$scrollTooltip(long window, double horizontal, double vertical,
                                          CallbackInfo ci) {
        if (vertical == 0.0 || !TooltipScrollState.active()) {
            return;
        }
        int step = Screen.hasShiftDown() ? Math.max(1, TooltipScrollState.shown - 1) : 1;
        int delta = -(int) Math.signum(vertical) * step;
        TooltipScrollState.scroll(delta);
        ci.cancel();
    }
}
