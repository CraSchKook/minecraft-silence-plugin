package ru.freekiss.silence.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import ru.freekiss.silence.Silence;
import ru.freekiss.silence.core.PlayerStateService;

public class DeathListener implements Listener {

    private final Silence plugin;

    public DeathListener(Silence plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        String template = plugin.getConfig().getString("death-message", "%player% умер");
        String text = template.replace("%player%", player.getName());
        Component message = Component.text(text, TextColor.color(0xAAAAAA));  // серый #AAAAAA

        PlayerStateService stateService = plugin.getPlayerStateService();
        plugin.getServer().getOnlinePlayers().forEach(p -> {
            if (stateService.canSee(p, player)) {
                p.sendMessage(message);
            }
        });

        event.setDeathMessage(null);
    }
}