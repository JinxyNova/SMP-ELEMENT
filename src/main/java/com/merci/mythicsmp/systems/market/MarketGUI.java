package com.merci.mythicsmp.systems.market;

import com.merci.mythicsmp.economy.EconomyManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/** Construit l'inventaire paginé du Marché des Joueurs (45 annonces par page). */
public class MarketGUI {

    private static final int ITEMS_PER_PAGE = 45;
    public static final int PREV_SLOT = 45;
    public static final int NEXT_SLOT = 53;
    public static final int CLOSE_SLOT = 49;

    private final MarketManager market;

    public MarketGUI(MarketManager market) {
        this.market = market;
    }

    public Inventory create(int page) {
        MarketHolder holder = new MarketHolder(page);
        Inventory inventory = Bukkit.createInventory(holder, 54,
                Component.text("Marché des Joueurs — Page " + (page + 1)));
        holder.setInventory(inventory);

        List<MarketListing> listings = market.all();
        int from = page * ITEMS_PER_PAGE;
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int listingIndex = from + i;
            if (listingIndex >= listings.size()) break;
            MarketListing listing = listings.get(listingIndex);
            inventory.setItem(i, displayItem(listing));
            holder.mapSlot(i, listing.getId());
        }

        if (page > 0) inventory.setItem(PREV_SLOT, navButton("← Page précédente"));
        if (from + ITEMS_PER_PAGE < listings.size()) inventory.setItem(NEXT_SLOT, navButton("Page suivante →"));
        inventory.setItem(CLOSE_SLOT, closeButton());

        return inventory;
    }

    private ItemStack displayItem(MarketListing listing) {
        ItemStack display = listing.getItem().clone();
        ItemMeta meta = display.getItemMeta();
        List<Component> lore = meta.lore();
        lore = lore == null ? new ArrayList<>() : new ArrayList<>(lore);
        lore.add(Component.empty());
        lore.add(Component.text("Vendeur : " + listing.getSellerName(), NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Prix : " + EconomyManager.format(listing.getPrice()), NamedTextColor.GREEN)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Clique pour acheter", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        display.setItemMeta(meta);
        return display;
    }

    private ItemStack navButton(String label) {
        ItemStack button = new ItemStack(Material.ARROW);
        ItemMeta meta = button.getItemMeta();
        meta.displayName(Component.text(label, NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        button.setItemMeta(meta);
        return button;
    }

    private ItemStack closeButton() {
        ItemStack button = new ItemStack(Material.BARRIER);
        ItemMeta meta = button.getItemMeta();
        meta.displayName(Component.text("Fermer", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        button.setItemMeta(meta);
        return button;
    }
}
