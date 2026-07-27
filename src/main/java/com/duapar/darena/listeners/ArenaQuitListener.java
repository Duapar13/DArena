package com.duapar.darena.listeners;

import com.duapar.darena.manager.ArenaManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class ArenaQuitListener implements Listener {

    private final ArenaManager arenaManager;

    public ArenaQuitListener(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        arenaManager.leaveOnQuit(event.getPlayer());
    }
}
