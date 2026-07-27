package com.duapar.darena;

import com.duapar.darena.commands.ArenaCommand;
import com.duapar.darena.integration.DAPIHook;
import com.duapar.darena.listeners.ArenaDamageListener;
import com.duapar.darena.listeners.ArenaMoveListener;
import com.duapar.darena.listeners.ArenaQuitListener;
import com.duapar.darena.manager.ArenaManager;
import com.duapar.darena.storage.ArenaStorage;
import com.duapar.darena.storage.MySQLArenaStorage;
import com.duapar.darena.storage.YamlArenaStorage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class DArena extends JavaPlugin {

    private ArenaStorage storage;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        String storageType = getConfig().getString("storage.type", "local");
        if ("mysql".equalsIgnoreCase(storageType)) {
            storage = new MySQLArenaStorage(this,
                    getConfig().getString("storage.mysql.host", "localhost"),
                    getConfig().getInt("storage.mysql.port", 3306),
                    getConfig().getString("storage.mysql.database", "darena"),
                    getConfig().getString("storage.mysql.username", "root"),
                    getConfig().getString("storage.mysql.password", ""),
                    getConfig().getBoolean("storage.mysql.useSSL", false));
        } else {
            storage = new YamlArenaStorage(getDataFolder(), getLogger());
        }

        try {
            storage.init();
        } catch (Exception e) {
            getLogger().severe("Impossible d'initialiser le stockage (" + storageType + "): " + e.getMessage());
            getLogger().severe("Le plugin va se désactiver.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        ArenaManager arenaManager = new ArenaManager(storage);
        try {
            arenaManager.seed(storage.loadAll());
        } catch (Exception e) {
            getLogger().severe("Erreur lors du chargement des arènes existantes: " + e.getMessage());
        }

        ArenaCommand arenaCommand = new ArenaCommand(arenaManager);
        PluginCommand arena = getCommand("arena");
        if (arena != null) {
            arena.setExecutor(arenaCommand);
            arena.setTabCompleter(arenaCommand);
        }

        getServer().getPluginManager().registerEvents(new ArenaDamageListener(arenaManager), this);
        getServer().getPluginManager().registerEvents(new ArenaMoveListener(arenaManager), this);
        getServer().getPluginManager().registerEvents(new ArenaQuitListener(arenaManager), this);

        DAPIHook.registerArenaService(this, arenaManager);

        getLogger().info("DArena activé (" + arenaManager.listNames().size() + " arène(s), stockage: " + storageType + ").");
    }

    @Override
    public void onDisable() {
        if (storage != null) {
            storage.close();
        }
    }
}
