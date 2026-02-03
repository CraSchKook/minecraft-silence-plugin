package ru.freekiss.silence.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.freekiss.silence.Silence;
import ru.freekiss.silence.core.PlayerStateService;

public class JoinQuitListener implements Listener {

    private final Silence plugin;

    public JoinQuitListener(Silence plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String msgTemplate = plugin.getConfig().getString("join-message", "%player% присоединился");
        String msgText = msgTemplate.replace("%player%", player.getName());
        Component message = Component.text(msgText, TextColor.color(0xAAAAAA));  // серый #AAAAAA

        PlayerStateService stateService = plugin.getPlayerStateService();
        plugin.getServer().getOnlinePlayers().forEach(p -> {
            if (stateService.canSee(p, player)) {
                p.sendMessage(message);
            }
        });

        event.setJoinMessage(null);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        String msgTemplate = plugin.getConfig().getString("quit-message", "%player% покинул нас");
        String msgText = msgTemplate.replace("%player%", player.getName());
        Component message = Component.text(msgText, TextColor.color(0xAAAAAA));  // серый #AAAAAA

        PlayerStateService stateService = plugin.getPlayerStateService();
        plugin.getServer().getOnlinePlayers().forEach(p -> {
            if (stateService.canSee(p, player)) {
                p.sendMessage(message);
            }
        });

        event.setQuitMessage(null);
    }
}