package ru.freekiss.silence.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import ru.freekiss.silence.Silence;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Локальный /msg с сохранением ванильного поведения
 * TAB-комплит реализуется отдельным классом
 */
public class PrivateMessageListener implements Listener {

    private final Silence plugin;
    private final Pattern msgPattern = Pattern.compile("^/msg\\s+(\\S+)\\s+(.+)$", Pattern.CASE_INSENSITIVE);

    public PrivateMessageListener(Silence plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMsg(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage();
        Matcher matcher = msgPattern.matcher(message);

        if (!matcher.matches()) return;

        Player sender = event.getPlayer();
        String targetName = matcher.group(1);
        String msgText = matcher.group(2);

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            sender.sendMessage(Component.text("Игрок не найден.", TextColor.color(0xFF5555)));
            event.setCancelled(true);
            return;
        }

        // Отправляем сообщение
        Component formatted = Component.text("[PM] ")
                .append(Component.text(sender.getName() + ": ", TextColor.color(0xAAAAAA)))
                .append(Component.text(msgText, TextColor.color(0xDDDDDD)));

        sender.sendMessage(formatted); // для отправителя
        target.sendMessage(formatted); // для получателя

        event.setCancelled(true); // отменяем ванильное выполнение
    }
}