package ru.freekiss.silence.core;

import org.bukkit.entity.Player;

/**
 * Управляет состоянием игроков:
 * - локальная видимость
 * - админские права
 */
public class PlayerStateService {

    private final ProximityService proximityService;
    private final String adminPermission;

    public PlayerStateService(ProximityService proximityService, String adminPermission) {
        this.proximityService = proximityService;
        this.adminPermission = adminPermission;
    }

    /**
     * Проверка, является ли игрок админом
     */
    public boolean isAdmin(Player player) {
        return player != null && player.hasPermission(adminPermission);
    }

    /**
     * Проверка, видит ли viewer игрока target
     */
    public boolean canSee(Player viewer, Player target) {
        if (viewer == null || target == null) return false;
        return isAdmin(viewer) || proximityService.inRange(viewer, target);
    }
}
