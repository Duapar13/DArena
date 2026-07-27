package com.duapar.darena.model;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class Arena {

    private final String name;
    private final World world;
    private final double x1;
    private final double y1;
    private final double z1;
    private final double x2;
    private final double y2;
    private final double z2;
    private Location spawn;
    private final List<ItemStack> kit;

    public Arena(String name, World world, double x1, double y1, double z1, double x2, double y2, double z2,
                 Location spawn, List<ItemStack> kit) {
        this.name = name;
        this.world = world;
        this.x1 = Math.min(x1, x2);
        this.y1 = Math.min(y1, y2);
        this.z1 = Math.min(z1, z2);
        this.x2 = Math.max(x1, x2);
        this.y2 = Math.max(y1, y2);
        this.z2 = Math.max(z1, z2);
        this.spawn = spawn;
        this.kit = new ArrayList<>(kit);
    }

    public String getName() {
        return name;
    }

    public World getWorld() {
        return world;
    }

    public double getX1() {
        return x1;
    }

    public double getY1() {
        return y1;
    }

    public double getZ1() {
        return z1;
    }

    public double getX2() {
        return x2;
    }

    public double getY2() {
        return y2;
    }

    public double getZ2() {
        return z2;
    }

    public Location getSpawn() {
        return spawn;
    }

    public void setSpawn(Location spawn) {
        this.spawn = spawn;
    }

    public List<ItemStack> getKit() {
        return kit;
    }

    public boolean contains(Location location) {
        if (!location.getWorld().equals(world)) {
            return false;
        }
        return location.getX() >= x1 && location.getX() <= x2
                && location.getY() >= y1 && location.getY() <= y2
                && location.getZ() >= z1 && location.getZ() <= z2;
    }
}
