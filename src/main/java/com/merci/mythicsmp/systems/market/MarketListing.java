package com.merci.mythicsmp.systems.market;

import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/** Une annonce de vente sur le marché : vendeur, objet, prix fixe. */
public class MarketListing {

    private final UUID id;
    private final UUID seller;
    private final String sellerName;
    private final ItemStack item;
    private final double price;
    private final long createdAt;

    public MarketListing(UUID id, UUID seller, String sellerName, ItemStack item, double price, long createdAt) {
        this.id = id;
        this.seller = seller;
        this.sellerName = sellerName;
        this.item = item;
        this.price = price;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSeller() {
        return seller;
    }

    public String getSellerName() {
        return sellerName;
    }

    public ItemStack getItem() {
        return item;
    }

    public double getPrice() {
        return price;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
