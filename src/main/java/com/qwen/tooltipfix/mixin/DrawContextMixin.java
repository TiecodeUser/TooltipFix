package com.qwen.tooltipfix.mixin;

import com.qwen.tooltipfix.TooltipFix;
import com.qwen.tooltipfix.TooltipFixConfig;
import com.qwen.tooltipfix.TooltipScrollState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(DrawContext.class)
public abstract class DrawContextMixin {

    /**
     * 所有原版 tooltip 渲染的最终汇聚点。
     * 超长时：固定显示第一行（物品名），正文按窗口滚动，末尾追加进度提示。
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    @ModifyVariable(
            method = "drawTooltip(Lnet/minecraft/client/font/TextRenderer;Ljava/util/List;IILnet/minecraft/client/gui/tooltip/TooltipPositioner;)V",
            at = @At("HEAD"), argsOnly = true)
    private List tooltipfix$limit(List components) {
        TooltipFixConfig cfg = TooltipFix.config();
        if (!cfg.enabled || components == null || components.size() <= cfg.maxVisibleLines) {
            TooltipScrollState.clear();
            return components;
        }
        int total = components.size();
        int shown = cfg.maxVisibleLines;
        int bodyTotal = total - 1;
        int bodyShown = shown - 1;
        int maxOffset = Math.max(0, bodyTotal - bodyShown);
        if (TooltipScrollState.offset > maxOffset) {
            TooltipScrollState.offset = maxOffset;
        }
        int offset = TooltipScrollState.offset;

        List out = new ArrayList(shown + 1);
        out.add(components.get(0));
        out.addAll(components.subList(1 + offset, 1 + offset + Math.min(bodyShown, bodyTotal - offset)));
        Text hint = Text.translatable("tooltipfix.scroll_hint",
                        offset + 1, offset + Math.min(bodyShown, bodyTotal - offset), bodyTotal)
                .formatted(Formatting.DARK_GRAY, Formatting.ITALIC);
        out.add(TooltipComponent.of(Language.getInstance().reorder(hint)));

        TooltipScrollState.total = bodyTotal;
        TooltipScrollState.shown = bodyShown;
        TooltipScrollState.lastRenderNanos = System.nanoTime();
        return out;
    }
}
