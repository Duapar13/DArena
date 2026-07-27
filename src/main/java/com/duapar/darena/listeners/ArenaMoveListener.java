package com.duapar.darena.listeners;

import com.duapar.darena.manager.ArenaManager;
import com.duapar.darena.model.Arena;
import com.duapar.darena.util.Msg;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class ArenaMoveListener implements Listener {

    private final ArenaManager arenaManager;

    public ArenaMoveListener(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null || event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockY() == event.getTo().getBlockY()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }
        Player player = event.getPlayer();
        Arena arena = arenaManager.getArenaOf(player.getUniqueId());
        if (arena == null || arena.contains(event.getTo())) {
            return;
        }
        arenaManager.leave(player);
        Msg.error(player, "Tu es sorti de l'arène '" + arena.getName() + "', tu as été renvoyé.");
    }
}
