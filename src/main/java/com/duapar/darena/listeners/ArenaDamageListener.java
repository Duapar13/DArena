package com.duapar.darena.listeners;

import com.duapar.darena.manager.ArenaManager;
import com.duapar.darena.model.Arena;
import com.duapar.darena.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

/**
 * Comme DDuel : jamais de vraie mort en arène. Tout dégât qui ferait passer
 * un joueur sous 0 PV est annulé, il est éliminé (renvoyé, inventaire
 * restauré) - quelle que soit la cause du dégât.
 */
public class ArenaDamageListener implements Listener {

    private final ArenaManager arenaManager;

    public ArenaDamageListener(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player victim = (Player) event.getEntity();
        if (!arenaManager.isInSession(victim.getUniqueId())) {
            return;
        }
        if (event.getFinalDamage() < victim.getHealth()) {
            return;
        }
        event.setCancelled(true);

        Arena arena = arenaManager.getArenaOf(victim.getUniqueId());
        arenaManager.leave(victim);
        Msg.error(victim, "Tu as été éliminé de l'arène '" + (arena != null ? arena.getName() : "?") + "'.");
        if (arena != null) {
            Bukkit.broadcastMessage(Msg.PREFIX + ChatColor.GOLD + victim.getName() + ChatColor.YELLOW
                    + " a été éliminé de l'arène " + ChatColor.DARK_AQUA + arena.getName() + ChatColor.YELLOW + ".");
        }
    }
}
