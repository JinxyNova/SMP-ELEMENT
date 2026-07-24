package com.merci.mythicsmp.systems.forge;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Sert uniquement à reconnaître "cet inventaire ouvert est la GUI de la Forge". */
public class ForgeHolder implements InventoryHolder {

    private Inventory inventory;

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    /** Slot où le joueur pose l'objet à améliorer. */
    public static final int INPUT_SLOT = 11;

    /** Bouton d'info + confirmation. */
    public static final int CONFIRM_SLOT = 15;
}
