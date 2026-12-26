package com.qwen.tooltipfix.mixin;

import com.qwen.tooltipfix.TextWrap;
import com.qwen.tooltipfix.TooltipCache;
import com.qwen.tooltipfix.TooltipFix;
import com.qwen.tooltipfix.TooltipFixConfig;
import com.qwen.tooltipfix.TooltipScrollState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(Screen.class)
public abstract class ScreenMixin {

    @Inject(method = "getTooltipFromItem", at = @At("HEAD"), cancellable = true)
    private static void tooltipfix$cacheAndWrap(MinecraftClient client, ItemStack stack,
                                         CallbackInfoReturnable<List<Text>> cir) {
        TooltipFixConfig cfg = TooltipFix.config();
        boolean advanced = client.options.advancedItemTooltips;
        TooltipCache.Key key = new TooltipCache.Key(stack.getItem(), stack.getComponents(),
                advanced, client.player != null);
        TooltipScrollState.onTooltipKey(key);

        if (!cfg.enabled || !cfg.cacheEnabled) {
            return;
        }
        List<Text> cached = TooltipCache.get(key);
        if (cached != null) {
            cir.setReturnValue(cached);
            return;
        }
        List<Text> lines = stack.getTooltip(Item.TooltipContext.create(client.world),
                client.player, advanced ? TooltipType.ADVANCED : TooltipType.BASIC);

        List<Text> result = new ArrayList<>(lines.size());
        TextRenderer font = client.textRenderer;
        for (Text line : lines) {
            if (cfg.wrapEnabled) {
                result.addAll(TextWrap.wrap(line, font, cfg.maxLineWidth));
            } else {
                result.add(line);
            }
            if (result.size() >= cfg.hardLineCap) {
                result.add(Text.translatable("tooltipfix.truncated", cfg.hardLineCap)
                        .formatted(Formatting.RED));
                break;
            }
        }
        List<Text> immutable = List.copyOf(result);
        TooltipCache.put(key, immutable);
        cir.setReturnValue(immutable);
    }
}
