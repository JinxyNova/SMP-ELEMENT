package com.merci.mythicsmp.items;

import com.merci.mythicsmp.utils.ItemIdentifier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation générique d'un objet mythique "passif" (pas de comportement
 * spécial codé en dur) : nom, lore, rareté et un léger effet de brillance.
 * Sert de socle pour la majorité des objets du registre ; un comportement
 * spécifique se code séparément dans un Listener dédié qui vérifie l'id via
 * ItemIdentifier.
 */
public class GenericMythicItem implements MythicItem {

    private final Plugin plugin;
    private final String id;
    private final String name;
    private final ItemRarity rarity;
    private final Material material;
    private final List<String> loreLines;
    private final boolean glow;

    public GenericMythicItem(Plugin plugin, String id, String name, ItemRarity rarity,
                              Material material, List<String> loreLines, boolean glow) {
        this.plugin = plugin;
        this.id = id;
        this.name = name;
        this.rarity = rarity;
        this.material = material;
        this.loreLines = loreLines;
        this.glow = glow;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ItemRarity getRarity() {
        return rarity;
    }

    @Override
    public ItemStack createItemStack() {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();

        meta.displayName(Component.text(name, rarity.getColor()).decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        for (String line : loreLines) {
            lore.add(Component.text(line, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        }
        lore.add(Component.empty());
        lore.add(Component.text("★ " + rarity.getLabel(), rarity.getColor()).decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);

        if (glow) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        ItemIdentifier.setId(plugin, meta, id);
        stack.setItemMeta(meta);
        return stack;
    }
}
