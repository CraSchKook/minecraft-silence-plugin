package ru.freekiss.silence;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import ru.freekiss.silence.core.BukkitVisibility;
import ru.freekiss.silence.core.PlayerStateService;
import ru.freekiss.silence.core.ProximityService;
import ru.freekiss.silence.listener.DeathListener;
import ru.freekiss.silence.listener.JoinQuitListener;
import ru.freekiss.silence.listener.LocalChatListener;
import ru.freekiss.silence.listener.PrivateMessageListener;
// import ru.freekiss.silence.packet.TabPacketInterceptor;
import ru.freekiss.silence.tabcomplete.PrivateMessageTabCompleter;

public final class Silence extends JavaPlugin {

    private ProximityService proximityService;
    private PlayerStateService stateService;
    private BukkitVisibility bukkitVisibility;
//    private TabPacketInterceptor tabInterceptor;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        int radius = getConfig().getInt("local-radius", 100);
        long refreshTicks = getConfig().getLong("tab-refresh-ticks", 20L);
        String adminPerm = getConfig().getString("admin-permission", "silence.admin");

        this.proximityService = new ProximityService(radius);
        this.stateService = new PlayerStateService(proximityService, adminPerm);
        this.bukkitVisibility = new BukkitVisibility(this, stateService, refreshTicks);
        this.bukkitVisibility.start();

        // Регистрация слушателей событий
        getServer().getPluginManager().registerEvents(new LocalChatListener(this), this);
        getServer().getPluginManager().registerEvents(new JoinQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new DeathListener(this), this);
        getServer().getPluginManager().registerEvents(new PrivateMessageListener(this), this); // Добавлена регистрация

        // Обработчик выхода игрока → чистим кэш видимости
        getServer().getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onQuit(PlayerQuitEvent event) {
                bukkitVisibility.removePlayer(event.getPlayer());
            }
        }, this);

        // Перехват пакетов для дополнительной фильтрации таба (на случай, если hidePlayer недостаточно)
        // this.tabInterceptor = new TabPacketInterceptor(this);
        // tabInterceptor.register();

        // TAB-комплит для команды /msg
        if (getCommand("msg") != null) {
            getCommand("msg").setTabCompleter(new PrivateMessageTabCompleter(this));
        }

        getLogger().info("Silence 2.0 enabled | Radius: " + radius + " | Refresh: " + refreshTicks + " ticks");
    }

    @Override
    public void onDisable() {
        if (bukkitVisibility != null) {
            bukkitVisibility.stop();
        }
        getLogger().info("Silence 2.0 disabled");
    }

    public ProximityService getProximityService() {
        return proximityService;
    }

    public PlayerStateService getPlayerStateService() {
        return stateService;
    }

    public BukkitVisibility getBukkitVisibility() {
        return bukkitVisibility;
    }
}