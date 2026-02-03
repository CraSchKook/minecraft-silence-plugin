package ru.freekiss.silence.core;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Сервис определения близости игроков.
 * Оптимизирован:
 * - сначала проверка мира
 * - затем chunk (быстро)
 * - затем distanceSquared (точно)
 */
public class ProximityService {

    private final double radius;
    private final double radiusSquared;
    private final int chunkRadius;

    public ProximityService(double radius) {
        this.radius = radius;
        this.radiusSquared = radius * radius;
        this.chunkRadius = (int) Math.ceil(radius / 16.0); // радиус в чанках
    }

    public double getRadius() {
        return radius;
    }

    public boolean inRange(Player a, Player b) {
        if (a == null || b == null) return false;
        if (a == b) return false;

        // 1) мир
        if (!a.getWorld().equals(b.getWorld())) return false;

        Location la = a.getLocation();
        Location lb = b.getLocation();

        // 2) быстрый фильтр по чанкам (очень дешёвый)
        int dxChunk = Math.abs(la.getChunk().getX() - lb.getChunk().getX());
        int dzChunk = Math.abs(la.getChunk().getZ() - lb.getChunk().getZ());

        if (dxChunk > chunkRadius || dzChunk > chunkRadius) return false;

        // 3) точный расчёт расстояния (без sqrt)
        double dx = la.getX() - lb.getX();
        double dy = la.getY() - lb.getY(); // теперь 3D
        double dz = la.getZ() - lb.getZ();

        return (dx * dx + dy * dy + dz * dz) <= radiusSquared;
    }
}
