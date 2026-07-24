package com.merci.mythicsmp.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/** Lit/écrit l'id mythique persistant stocké dans le PersistentDataContainer d'un ItemStack. */
public final class ItemIdentifier {

    private static final String KEY = "mythic_item_id";

    private ItemIdentifier() {
    }

    public static NamespacedKey key(Plugin plugin) {
        return new NamespacedKey(plugin, KEY);
    }

    public static void setId(Plugin plugin, ItemMeta meta, String id) {
        meta.getPersistentDataContainer().set(key(plugin), PersistentDataType.STRING, id);
    }

    public static String getId(Plugin plugin, ItemStack stack) {
        if (stack == null || stack.getItemMeta() == null) return null;
        return stack.getItemMeta().getPersistentDataContainer().get(key(plugin), PersistentDataType.STRING);
    }
}
