package com.duapar.darena.manager;

import com.duapar.darena.integration.DAPIHook;
import com.duapar.darena.model.Arena;
import com.duapar.darena.model.ArenaSession;
import com.duapar.darena.storage.ArenaStorage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

public class ArenaManager {

    private final ArenaStorage storage;
    private final Map<String, Arena> arenas = new HashMap<>();
    private final Map<UUID, ArenaSession> sessions = new HashMap<>();

    public ArenaManager(ArenaStorage storage) {
        this.storage = storage;
    }

    public void seed(List<Arena> loaded) {
        arenas.clear();
        for (Arena arena : loaded) {
            arenas.put(arena.getName().toLowerCase(), arena);
        }
    }

    public Arena create(Player admin, String name) {
        String key = name.toLowerCase();
        if (arenas.containsKey(key)) {
            throw new ArenaException("Une arène '" + name + "' existe déjà.");
        }
        Location pos1 = DAPIHook.getSelectionPos1(admin.getUniqueId());
        Location pos2 = DAPIHook.getSelectionPos2(admin.getUniqueId());
        if (pos1 == null || pos2 == null) {
            throw new ArenaException("Fais d'abord une sélection avec DWorldEdit (les deux coins de l'arène).");
        }
        Arena arena = new Arena(name, pos1.getWorld(), pos1.getX(), pos1.getY(), pos1.getZ(),
                pos2.getX(), pos2.getY(), pos2.getZ(), admin.getLocation(), new ArrayList<>());
        arenas.put(key, arena);
        storage.save(arena);
        return arena;
    }

    public void delete(String name) {
        Arena arena = getOrThrow(name);
        arenas.remove(arena.getName().toLowerCase());
        storage.delete(arena.getName());
    }

    public void setKit(Player admin, String name) {
        Arena arena = getOrThrow(name);
        List<ItemStack> kit = new ArrayList<>();
        for (ItemStack item : admin.getInventory().getContents()) {
            if (item != null && !item.getType().isAir()) {
                kit.add(item.clone());
            }
        }
        arena.getKit().clear();
        arena.getKit().addAll(kit);
        storage.save(arena);
    }

    public void setSpawn(Player admin, String name) {
        Arena arena = getOrThrow(name);
        arena.setSpawn(admin.getLocation());
        storage.save(arena);
    }

    public Arena getOrThrow(String name) {
        Arena arena = arenas.get(name.toLowerCase());
        if (arena == null) {
            throw new ArenaException("Arène inconnue: " + name + ".");
        }
        return arena;
    }

    public List<String> listNames() {
        return new ArrayList<>(new TreeSet<>(arenas.keySet()));
    }

    public boolean isInSession(UUID playerId) {
        return sessions.containsKey(playerId);
    }

    public ArenaSession getSession(UUID playerId) {
        return sessions.get(playerId);
    }

    public Arena getArenaOf(UUID playerId) {
        ArenaSession session = sessions.get(playerId);
        return session == null ? null : arenas.get(session.getArenaName().toLowerCase());
    }

    public void join(Player player, String name) {
        if (isInSession(player.getUniqueId())) {
            throw new ArenaException("Tu es déjà dans une arène.");
        }
        Arena arena = getOrThrow(name);
        PlayerInventory inv = player.getInventory();
        ArenaSession session = new ArenaSession(arena.getName(), inv.getContents().clone(),
                inv.getArmorContents().clone(), player.getLocation());
        sessions.put(player.getUniqueId(), session);

        inv.clear();
        inv.setArmorContents(new ItemStack[4]);
        for (ItemStack item : arena.getKit()) {
            Map<Integer, ItemStack> leftover = inv.addItem(item.clone());
            leftover.values().forEach(extra -> player.getWorld().dropItem(arena.getSpawn(), extra));
        }
        player.teleport(arena.getSpawn());
        heal(player);
    }

    /** @return {@code true} si le joueur a bien été retiré d'une session active. */
    public boolean leave(Player player) {
        ArenaSession session = sessions.remove(player.getUniqueId());
        if (session == null) {
            return false;
        }
        PlayerInventory inv = player.getInventory();
        inv.setContents(session.getSavedInventory());
        inv.setArmorContents(session.getSavedArmor());
        player.teleport(session.getSavedLocation());
        heal(player);
        return true;
    }

    /** Version best-effort pour PlayerQuitEvent : pas de téléportation (le joueur part), juste l'inventaire. */
    public void leaveOnQuit(Player player) {
        ArenaSession session = sessions.remove(player.getUniqueId());
        if (session == null) {
            return;
        }
        PlayerInventory inv = player.getInventory();
        inv.setContents(session.getSavedInventory());
        inv.setArmorContents(session.getSavedArmor());
    }

    private void heal(Player player) {
        double max = player.getAttribute(Attribute.MAX_HEALTH) != null
                ? player.getAttribute(Attribute.MAX_HEALTH).getValue() : 20.0;
        player.setHealth(max);
        player.setFireTicks(0);
    }

    public List<UUID> playersIn(String arenaName) {
        return sessions.entrySet().stream()
                .filter(e -> e.getValue().getArenaName().equalsIgnoreCase(arenaName))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
