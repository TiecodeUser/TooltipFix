package com.qwen.tooltipfix;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 超宽单行按像素宽度自动换行，保留原有颜色/格式。 */
public final class TextWrap {
    private record Seg(Style style, String text) {}

    private TextWrap() {}

    public static List<Text> wrap(Text line, TextRenderer font, int maxWidth) {
        if (font.getWidth(line) <= maxWidth) {
            return List.of(line);
        }
        List<Seg> segs = new ArrayList<>();
        line.visit((style, str) -> {
            segs.add(new Seg(style, str));
            return Optional.empty();
        }, Style.EMPTY);

        List<Text> out = new ArrayList<>();
        MutableText cur = Text.empty();
        int curWidth = 0;
        for (Seg seg : segs) {
            String s = seg.text();
            int i = 0;
            while (i < s.length()) {
                int cp = s.codePointAt(i);
                String ch = new String(Character.toChars(cp));
                int w = font.getWidth(ch);
                if (curWidth > 0 && curWidth + w > maxWidth) {
                    out.add(cur);
                    cur = Text.empty();
                    curWidth = 0;
                }
                cur.append(Text.literal(ch).setStyle(seg.style()));
                curWidth += w;
                i += Character.charCount(cp);
            }
        }
        if (curWidth > 0) {
            out.add(cur);
        }
        return out.isEmpty() ? List.of(line) : out;
    }
}
