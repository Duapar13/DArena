package com.duapar.darena.model;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

public class ArenaSession {

    private final String arenaName;
    private final ItemStack[] savedInventory;
    private final ItemStack[] savedArmor;
    private final Location savedLocation;

    public ArenaSession(String arenaName, ItemStack[] savedInventory, ItemStack[] savedArmor, Location savedLocation) {
        this.arenaName = arenaName;
        this.savedInventory = savedInventory;
        this.savedArmor = savedArmor;
        this.savedLocation = savedLocation;
    }

    public String getArenaName() {
        return arenaName;
    }

    public ItemStack[] getSavedInventory() {
        return savedInventory;
    }

    public ItemStack[] getSavedArmor() {
        return savedArmor;
    }

    public Location getSavedLocation() {
        return savedLocation;
    }
}
