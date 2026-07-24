package com.merci.mythicsmp.items;

import org.bukkit.inventory.ItemStack;

/** Contrat minimal pour un objet mythique enregistré dans l'ItemRegistry. */
public interface MythicItem {

    String getId();

    String getName();

    ItemRarity getRarity();

    /** Construit une nouvelle instance de l'ItemStack (nom, lore, rareté, id persistant). */
    ItemStack createItemStack();
}
