package ru.freekiss.silence.tabcomplete;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.freekiss.silence.Silence;
import ru.freekiss.silence.core.BukkitVisibility;

import java.util.List;
import java.util.stream.Collectors;

/**
 * TAB-комплит для /msg с фильтром по локальному радиусу.
 * Использует видимость из BukkitVisibility.
 */
public class PrivateMessageTabCompleter implements TabCompleter {

    private final Silence plugin;

    public PrivateMessageTabCompleter(Silence plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player player)) return null;
        if (!command.getName().equalsIgnoreCase("msg")) return null;
        if (args.length != 1) return null;

        String start = args[0].toLowerCase();

        boolean filterByRadius = plugin.getConfig().getBoolean("tab-filter-radius", true);
        String adminPerm = plugin.getConfig().getString("admin-permission", "silence.admin");
        boolean isAdmin = player.hasPermission(adminPerm);

        BukkitVisibility visibility = plugin.getBukkitVisibility();

        return Bukkit.getOnlinePlayers().stream()
                .filter(p -> !p.equals(player))
                .filter(p -> isAdmin || !filterByRadius || visibility.getVisiblePlayers(player).contains(p))
                .map(Player::getName)
                .filter(name -> name.toLowerCase().startsWith(start))
                .sorted()
                .collect(Collectors.toList());
    }
}
