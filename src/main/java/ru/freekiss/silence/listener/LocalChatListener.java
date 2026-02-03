package ru.freekiss.silence.listener;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import ru.freekiss.silence.Silence;

import java.util.List;

public class LocalChatListener implements Listener {

    private final double chatRadiusSquared;

    public LocalChatListener(Silence plugin) {
        double radius = plugin.getConfig().getDouble("local-radius", 100.0);
        this.chatRadiusSquared = radius * radius;
    }

    @EventHandler
    public void onLocalChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();
        Location loc = sender.getLocation();

        List<Player> nearby = sender.getWorld().getPlayers().stream()
                .filter(p -> !p.equals(sender) && p.getLocation().distanceSquared(loc) <= chatRadiusSquared)
                .toList();

        if (nearby.isEmpty()) {
            event.setCancelled(true);
            sender.sendMessage("§7Вас никто не услышал"); // Изменено на серый цвет
        } else {
            event.getRecipients().clear();
            event.getRecipients().addAll(nearby);
            event.getRecipients().add(sender); // Добавляем отправителя, чтобы он видел своё сообщение
        }
    }
}