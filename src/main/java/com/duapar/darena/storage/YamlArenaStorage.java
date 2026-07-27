package com.duapar.darena.storage;

import com.duapar.darena.model.Arena;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class YamlArenaStorage implements ArenaStorage {

    private final File file;
    private final Logger logger;
    private YamlConfiguration config;

    public YamlArenaStorage(File dataFolder, Logger logger) {
        this.file = new File(new File(dataFolder, "data"), "arenas.yml");
        this.logger = logger;
    }

    @Override
    public void init() throws IOException {
        File dir = file.getParentFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Impossible de créer le dossier de données " + dir);
        }
        if (!file.exists() && !file.createNewFile()) {
            throw new IOException("Impossible de créer " + file);
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public List<Arena> loadAll() {
        List<Arena> result = new ArrayList<>();
        ConfigurationSection root = config.getConfigurationSection("arenas");
        if (root == null) {
            return result;
        }
        for (String name : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(name);
            if (section == null) {
                continue;
            }
            World world = Bukkit.getWorld(section.getString("world", ""));
            if (world == null) {
                logger.log(Level.WARNING, "Monde introuvable pour l'arène " + name + ", ignorée.");
                continue;
            }
            Location spawn = new Location(world, section.getDouble("spawn.x"), section.getDouble("spawn.y"), section.getDouble("spawn.z"));
            List<ItemStack> kit = ItemSerialization.deserializeList(section.getString("kit", ""));
            Arena arena = new Arena(name, world,
                    section.getDouble("x1"), section.getDouble("y1"), section.getDouble("z1"),
                    section.getDouble("x2"), section.getDouble("y2"), section.getDouble("z2"),
                    spawn, kit);
            result.add(arena);
        }
        return result;
    }

    @Override
    public synchronized void save(Arena arena) {
        String base = "arenas." + arena.getName();
        config.set(base + ".world", arena.getWorld().getName());
        config.set(base + ".x1", arena.getX1());
        config.set(base + ".y1", arena.getY1());
        config.set(base + ".z1", arena.getZ1());
        config.set(base + ".x2", arena.getX2());
        config.set(base + ".y2", arena.getY2());
        config.set(base + ".z2", arena.getZ2());
        config.set(base + ".spawn.x", arena.getSpawn().getX());
        config.set(base + ".spawn.y", arena.getSpawn().getY());
        config.set(base + ".spawn.z", arena.getSpawn().getZ());
        config.set(base + ".kit", ItemSerialization.serializeList(arena.getKit()));
        save();
    }

    @Override
    public synchronized void delete(String name) {
        config.set("arenas." + name, null);
        save();
    }

    @Override
    public void close() {
        save();
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Impossible de sauvegarder " + file, e);
        }
    }
}
