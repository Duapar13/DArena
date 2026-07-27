package com.duapar.darena.storage;

import com.duapar.darena.model.Arena;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class MySQLArenaStorage implements ArenaStorage {

    private final JavaPlugin plugin;
    private final String url;
    private final String username;
    private final String password;

    private Connection connection;

    public MySQLArenaStorage(JavaPlugin plugin, String host, int port, String database,
                              String username, String password, boolean useSSL) {
        this.plugin = plugin;
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=" + useSSL + "&allowPublicKeyRetrieval=true&autoReconnect=true";
        this.username = username;
        this.password = password;
    }

    @Override
    public void init() throws Exception {
        Class.forName(com.mysql.cj.jdbc.Driver.class.getName());
        connect();
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS darena_arenas (" +
                    "name VARCHAR(64) PRIMARY KEY," +
                    "world VARCHAR(64) NOT NULL," +
                    "x1 DOUBLE NOT NULL, y1 DOUBLE NOT NULL, z1 DOUBLE NOT NULL," +
                    "x2 DOUBLE NOT NULL, y2 DOUBLE NOT NULL, z2 DOUBLE NOT NULL," +
                    "spawn_x DOUBLE NOT NULL, spawn_y DOUBLE NOT NULL, spawn_z DOUBLE NOT NULL," +
                    "kit_data LONGTEXT NOT NULL)");
        }
    }

    private void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, username, password);
        }
    }

    @Override
    public List<Arena> loadAll() throws SQLException {
        List<Arena> result = new ArrayList<>();
        connect();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM darena_arenas")) {
            while (rs.next()) {
                World world = Bukkit.getWorld(rs.getString("world"));
                if (world == null) {
                    continue;
                }
                Location spawn = new Location(world, rs.getDouble("spawn_x"), rs.getDouble("spawn_y"), rs.getDouble("spawn_z"));
                List<ItemStack> kit = ItemSerialization.deserializeList(rs.getString("kit_data"));
                result.add(new Arena(rs.getString("name"), world,
                        rs.getDouble("x1"), rs.getDouble("y1"), rs.getDouble("z1"),
                        rs.getDouble("x2"), rs.getDouble("y2"), rs.getDouble("z2"),
                        spawn, kit));
            }
        }
        return result;
    }

    @Override
    public void save(Arena arena) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                connect();
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO darena_arenas (name, world, x1, y1, z1, x2, y2, z2, spawn_x, spawn_y, spawn_z, kit_data) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                                "ON DUPLICATE KEY UPDATE world = VALUES(world), x1 = VALUES(x1), y1 = VALUES(y1), " +
                                "z1 = VALUES(z1), x2 = VALUES(x2), y2 = VALUES(y2), z2 = VALUES(z2), " +
                                "spawn_x = VALUES(spawn_x), spawn_y = VALUES(spawn_y), spawn_z = VALUES(spawn_z), " +
                                "kit_data = VALUES(kit_data)")) {
                    ps.setString(1, arena.getName());
                    ps.setString(2, arena.getWorld().getName());
                    ps.setDouble(3, arena.getX1());
                    ps.setDouble(4, arena.getY1());
                    ps.setDouble(5, arena.getZ1());
                    ps.setDouble(6, arena.getX2());
                    ps.setDouble(7, arena.getY2());
                    ps.setDouble(8, arena.getZ2());
                    ps.setDouble(9, arena.getSpawn().getX());
                    ps.setDouble(10, arena.getSpawn().getY());
                    ps.setDouble(11, arena.getSpawn().getZ());
                    ps.setString(12, ItemSerialization.serializeList(arena.getKit()));
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Erreur MySQL lors de la sauvegarde de l'arène " + arena.getName(), e);
            }
        });
    }

    @Override
    public void delete(String name) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                connect();
                try (PreparedStatement ps = connection.prepareStatement("DELETE FROM darena_arenas WHERE name = ?")) {
                    ps.setString(1, name);
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Erreur MySQL lors de la suppression de l'arène " + name, e);
            }
        });
    }

    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Erreur lors de la fermeture de la connexion MySQL", e);
        }
    }
}
