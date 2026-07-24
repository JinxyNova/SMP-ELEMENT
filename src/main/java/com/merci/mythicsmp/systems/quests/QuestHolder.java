package com.merci.mythicsmp.systems.quests;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Sert à reconnaître "cet inventaire ouvert est la GUI des quêtes". */
public class QuestHolder implements InventoryHolder {

    private Inventory inventory;

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    /** Slots des 3 quêtes journalières affichées. */
    public static final int[] QUEST_SLOTS = {11, 13, 15};
}
