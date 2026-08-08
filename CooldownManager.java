package com.relics.plugin.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CooldownManager {
    private final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<>();

    public long getRemaining(UUID player, String key) {
        Map<String, Long> map = cooldowns.get(player);
        if (map == null) return 0;
        Long expires = map.get(key);
        if (expires == null) return 0;
        long remaining = expires - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    public boolean isOnCooldown(UUID player, String key) {
        return getRemaining(player, key) > 0;
    }

    public void setCooldown(UUID player, String key, long seconds) {
        cooldowns.computeIfAbsent(player, k -> new ConcurrentHashMap<>())
                .put(key, System.currentTimeMillis() + seconds * 1000L);
    }

    public void clear(UUID player) {
        cooldowns.remove(player);
    }
}
