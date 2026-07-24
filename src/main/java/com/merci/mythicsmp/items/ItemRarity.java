package com.merci.mythicsmp.items;

import net.kyori.adventure.text.format.NamedTextColor;

/** Rareté d'un objet mythique, du plus commun au plus puissant. */
public enum ItemRarity {
    COMMUN("Commun", NamedTextColor.WHITE),
    RARE("Rare", NamedTextColor.AQUA),
    EPIQUE("Épique", NamedTextColor.LIGHT_PURPLE),
    LEGENDAIRE("Légendaire", NamedTextColor.GOLD),
    MYTHIQUE("Mythique", NamedTextColor.RED);

    private final String label;
    private final NamedTextColor color;

    ItemRarity(String label, NamedTextColor color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public NamedTextColor getColor() {
        return color;
    }
}
