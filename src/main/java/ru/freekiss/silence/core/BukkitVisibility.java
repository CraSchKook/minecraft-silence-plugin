package ru.freekiss.silence.core;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Единая система видимости игроков:
 * - управление через Bukkit API (showPlayer/hidePlayer)
 * - кэш видимости
 * - обновление по scheduler
 * - админы видят всех
 */
public class BukkitVisibility {

    private final JavaPlugin plugin;
    private final PlayerStateService stateService;
    private final long refreshTicks;

    private boolean running = false;

    // Кэш видимости: viewer UUID -> Set<Target UUID>
    private final ConcurrentHashMap<UUID, Set<UUID>> visibilityCache = new ConcurrentHashMap<>();

    public BukkitVisibility(JavaPlugin plugin, PlayerStateService stateService, long refreshTicks) {
        this.plugin = plugin;
        this.stateService = stateService;
        this.refreshTicks = refreshTicks;
    }

    public void start() {
        if (running) return;
        running = true;
        Bukkit.getScheduler().runTaskTimer(plugin, this::refreshAll, refreshTicks, refreshTicks);
    }

    public void stop() {
        running = false;
        Bukkit.getScheduler().cancelTasks(plugin);
    }

    /**
     * Полное обновление видимости всех игроков
     */
    private void refreshAll() {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Set<UUID> visible = visibilityCache.computeIfAbsent(viewer.getUniqueId(), k -> ConcurrentHashMap.newKeySet());

            // Собираем текущих видимых в отдельный set, чтобы избежать ConcurrentModification
            Set<UUID> currentlyVisible = new java.util.HashSet<>(visible);

            for (Player target : Bukkit.getOnlinePlayers()) {
                if (viewer == target) continue;
                UUID tid = target.getUniqueId();

                boolean shouldBeVisible = stateService.canSee(viewer, target);

                if (shouldBeVisible) {
                    if (!currentlyVisible.contains(tid)) {
                        viewer.showPlayer(plugin, target);
                        visible.add(tid);
                    }
                } else {
                    if (currentlyVisible.contains(tid)) {
                        viewer.hidePlayer(plugin, target);
                        visible.remove(tid);
                    }
                }
            }
        }
    }

    /**
     * Удаление игрока из кэша при отключении
     */
    public void removePlayer(Player player) {
        UUID id = player.getUniqueId();
        visibilityCache.remove(id);

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (viewer.equals(player)) continue;
            Set<UUID> set = visibilityCache.get(viewer.getUniqueId());
            if (set != null) set.remove(id);
            viewer.hidePlayer(plugin, player);
        }
    }

    /**
     * Получить всех игроков, которых видит viewer
     */
    public Set<Player> getVisiblePlayers(Player viewer) {
        Set<UUID> ids = visibilityCache.getOrDefault(viewer.getUniqueId(), Set.of());
        Set<Player> result = ConcurrentHashMap.newKeySet();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (ids.contains(p.getUniqueId())) result.add(p);
        }
        return result;
    }
}
