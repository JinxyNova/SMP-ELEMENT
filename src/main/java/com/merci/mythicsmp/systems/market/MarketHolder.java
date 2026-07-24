package com.merci.mythicsmp.systems.market;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Sert à reconnaître la GUI du marché et à mapper chaque slot vers l'annonce affichée dessus. */
public class MarketHolder implements InventoryHolder {

    private Inventory inventory;
    private final int page;
    private final Map<Integer, UUID> slotToListing = new HashMap<>();

    public MarketHolder(int page) {
        this.page = page;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public int getPage() {
        return page;
    }

    public void mapSlot(int slot, UUID listingId) {
        slotToListing.put(slot, listingId);
    }

    public UUID getListingAt(int slot) {
        return slotToListing.get(slot);
    }
}
