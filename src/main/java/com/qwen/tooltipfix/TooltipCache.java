package com.qwen.tooltipfix;

import net.minecraft.item.Item;
import net.minecraft.component.ComponentMap;
import net.minecraft.text.Text;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 按 (物品, 组件数据, 高级提示开关, 是否有玩家) 缓存构建好的 tooltip 文本行，
 * 避免每帧重复计算属性修饰符/附魔/NBT 描述造成的卡顿甚至假死。
 */
public final class TooltipCache {
    public record Key(Item item, ComponentMap components, boolean advanced, boolean hasPlayer) {}

    private record Entry(List<Text> lines, long createdAt) {}

    private static Map<Key, Entry> map = Collections.synchronizedMap(
            new LinkedHashMap<Key, Entry>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Key, Entry> eldest) {
                    return size() > TooltipFix.config().cacheMaxEntries;
                }
            });

    public static List<Text> get(Key key) {
        Entry e = map.get(key);
        if (e == null) return null;
        long ttl = TooltipFix.config().cacheTtlMillis;
        if (ttl > 0 && System.currentTimeMillis() - e.createdAt() > ttl) {
            map.remove(key);
            return null;
        }
        return e.lines();
    }

    public static void put(Key key, List<Text> lines) {
        map.put(key, new Entry(lines, System.currentTimeMillis()));
    }
}
