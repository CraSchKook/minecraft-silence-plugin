/*package ru.freekiss.silence.packet;

//import com.comphenix.protocol.PacketType;
//import com.comphenix.protocol.ProtocolLibrary;
//import com.comphenix.protocol.events.ListenerPriority;
//import com.comphenix.protocol.events.PacketAdapter;
//import com.comphenix.protocol.events.PacketEvent;
//import com.comphenix.protocol.wrappers.PlayerInfoData;
//import com.comphenix.protocol.wrappers.WrappedGameProfile;
import org.bukkit.entity.Player;
import ru.freekiss.silence.Silence;
import ru.freekiss.silence.core.PlayerStateService;

import java.util.ArrayList;
import java.util.List;

public class TabPacketInterceptor {

    private final Silence plugin;
    private final PlayerStateService stateService;

    public TabPacketInterceptor(Silence plugin) {
        this.plugin = plugin;
        this.stateService = plugin.getPlayerStateService();
    }

    public void register() {
        ProtocolLibrary.getProtocolManager().addPacketListener(
                new PacketAdapter(plugin, ListenerPriority.NORMAL, PacketType.Play.Server.PLAYER_INFO) {

                    @Override
                    public void onPacketSending(PacketEvent event) {
                        if (event.isCancelled()) return;

                        Player receiver = event.getPlayer();
                        var packet = event.getPacket();

                        var dataLists = packet.getPlayerInfoDataLists();
                        if (dataLists.size() == 0) return;

                        // Пробуем индекс 0
                        List<PlayerInfoData> entries = dataLists.readSafely(0);
                        int writeIndex = 0;

                        // Fallback на индекс 1
                        if (entries == null || entries.isEmpty()) {
                            entries = dataLists.readSafely(1);
                            writeIndex = 1;
                            if (entries == null || entries.isEmpty()) {
                                return;
                            }
                        }

                        List<PlayerInfoData> filtered = new ArrayList<>();

                        for (PlayerInfoData data : entries) {
                            // КРИТИЧНАЯ ПРОВЕРКА: пропускаем null-элементы в списке
                            if (data == null) {
                                continue;  // или filtered.add(null); если нужно сохранить позицию, но обычно не нужно
                            }

                            WrappedGameProfile profile = data.getProfile();
                            if (profile == null || profile.getName() == null) {
                                // NPC / фейк / без имени — оставляем как есть
                                filtered.add(data);
                                continue;
                            }

                            String name = profile.getName();
                            Player target = plugin.getServer().getPlayerExact(name);

                            if (target == null || target == receiver) {
                                filtered.add(data);
                                continue;
                            }

                            // Проверка видимости
                            if (stateService.canSee(receiver, target)) {
                                filtered.add(data);
                            }
                            // иначе скрываем
                        }

                        // Записываем обратно
                        dataLists.write(writeIndex, filtered);
                    }
                }
        );

        plugin.getLogger().info("TabPacketInterceptor registered → filtering PLAYER_INFO packets (with null-safety)");
    }
}
 */