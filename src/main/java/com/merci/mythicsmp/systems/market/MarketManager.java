package com.merci.mythicsmp.systems.market;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Marché entre joueurs : annonces à prix fixe, persistées en YAML.
 * Les ItemStack sont sérialisés en Base64 (BukkitObjectOutputStream) car
 * YamlConfiguration ne gère pas nativement tous les NBT complexes.
 */
public class MarketManager {

    private final Plugin plugin;
    private final File file;
    private final Map<UUID, MarketListing> listings = new LinkedHashMap<>();

    public MarketManager(Plugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "marche.yml");
        load();
    }

    private void load() {
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String key : config.getKeys(false)) {
            try {
                UUID id = UUID.fromString(key);
                UUID seller = UUID.fromString(config.getString(key + ".seller"));
                String sellerName = config.getString(key + ".sellerName", "Inconnu");
                double price = config.getDouble(key + ".price");
                long createdAt = config.getLong(key + ".createdAt");
                ItemStack item = deserialize(config.getString(key + ".item"));
                if (item != null) {
                    listings.put(id, new MarketListing(id, seller, sellerName, item, price, createdAt));
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Annonce invalide ignorée dans marche.yml : " + key, e);
            }
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (MarketListing listing : listings.values()) {
            String key = listing.getId().toString();
            config.set(key + ".seller", listing.getSeller().toString());
            config.set(key + ".sellerName", listing.getSellerName());
            config.set(key + ".price", listing.getPrice());
            config.set(key + ".createdAt", listing.getCreatedAt());
            config.set(key + ".item", serialize(listing.getItem()));
        }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Impossible de sauvegarder marche.yml", e);
        }
    }

    private String serialize(ItemStack item) {
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream dataStream = new BukkitObjectOutputStream(byteStream)) {
            dataStream.writeObject(item);
            return Base64.getEncoder().encodeToString(byteStream.toByteArray());
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Échec de sérialisation d'un objet du marché", e);
            return "";
        }
    }

    private ItemStack deserialize(String data) {
        if (data == null || data.isEmpty()) return null;
        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(Base64.getDecoder().decode(data));
             BukkitObjectInputStream dataStream = new BukkitObjectInputStream(byteStream)) {
            return (ItemStack) dataStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            plugin.getLogger().log(Level.WARNING, "Échec de désérialisation d'un objet du marché", e);
            return null;
        }
    }

    public MarketListing addListing(UUID seller, String sellerName, ItemStack item, double price) {
        UUID id = UUID.randomUUID();
        MarketListing listing = new MarketListing(id, seller, sellerName, item.clone(), price, System.currentTimeMillis());
        listings.put(id, listing);
        save();
        return listing;
    }

    public MarketListing get(UUID id) {
        return listings.get(id);
    }

    public void remove(UUID id) {
        listings.remove(id);
        save();
    }

    public List<MarketListing> all() {
        return List.copyOf(listings.values());
    }

    public List<MarketListing> byPlayer(UUID player) {
        return listings.values().stream().filter(l -> l.getSeller().equals(player)).toList();
    }
}
