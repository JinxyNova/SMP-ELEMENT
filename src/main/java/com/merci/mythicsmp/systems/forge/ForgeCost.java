package com.merci.mythicsmp.systems.forge;

import org.bukkit.Material;

import java.util.Map;

/**
 * Coût et probabilité de réussite pour passer un objet mythique à la
 * rareté suivante. Les matériaux et les pièces sont consommés dans les
 * deux cas (réussite ou échec) : c'est le risque de la forge.
 */
public record ForgeCost(Map<Material, Integer> materials, double coins, double successChance) {

    public String materialsSummary() {
        StringBuilder sb = new StringBuilder();
        for (var entry : materials.entrySet()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(entry.getValue()).append("x ").append(prettyName(entry.getKey()));
        }
        return sb.toString();
    }

    private static String prettyName(Material material) {
        String[] parts = material.name().toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }
}
