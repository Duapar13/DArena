package com.duapar.darena.storage;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * (Dé)sérialise une liste d'ItemStack en une chaîne Base64 (un item par
 * segment séparé par "|", séparateur absent de l'alphabet Base64 standard),
 * pour la stocker aussi bien dans un fichier YAML que dans une colonne texte
 * MySQL avec le même code des deux côtés. Même principe que
 * DAuction/ItemSerialization, étendu à une liste pour représenter un kit.
 */
public final class ItemSerialization {

    private ItemSerialization() {
    }

    public static String serializeList(List<ItemStack> items) {
        StringBuilder sb = new StringBuilder();
        for (ItemStack item : items) {
            if (sb.length() > 0) {
                sb.append('|');
            }
            sb.append(serialize(item));
        }
        return sb.toString();
    }

    public static List<ItemStack> deserializeList(String data) {
        List<ItemStack> result = new ArrayList<>();
        if (data == null || data.isEmpty()) {
            return result;
        }
        for (String part : data.split("\\|")) {
            if (!part.isEmpty()) {
                result.add(deserialize(part));
            }
        }
        return result;
    }

    public static String serialize(ItemStack item) {
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream objectStream = new BukkitObjectOutputStream(byteStream)) {
            objectStream.writeObject(item);
            objectStream.flush();
            return Base64.getEncoder().encodeToString(byteStream.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de sérialiser l'ItemStack", e);
        }
    }

    public static ItemStack deserialize(String base64) {
        byte[] bytes = Base64.getDecoder().decode(base64);
        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(bytes);
             BukkitObjectInputStream objectStream = new BukkitObjectInputStream(byteStream)) {
            return (ItemStack) objectStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Impossible de désérialiser l'ItemStack", e);
        }
    }
}
