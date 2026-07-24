package com.merci.mythicsmp.systems.forge;

import com.merci.mythicsmp.economy.EconomyManager;
import com.merci.mythicsmp.items.ItemRarity;
import com.merci.mythicsmp.items.MythicItem;
import com.merci.mythicsmp.utils.ItemIdentifier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Système de forge : améliore un objet mythique d'un palier de rareté en
 * consommant des matériaux + des pièces, avec une chance d'échec qui
 * augmente à mesure que l'objet devient rare.
 *
 * Le niveau de forge (0 à 4) est stocké dans le PersistentDataContainer de
 * l'ITEM LUI-MÊME (mythic_forge_level), séparément de la rareté de base
 * définie dans le registre. La rareté affichée = rareté de base + niveau,
 * plafonnée à MYTHIQUE. Ça permet de forger n'importe quel objet mythique
 * du plugin sans avoir à dupliquer sa définition.
 */
public class ForgeManager {

    private final Plugin plugin;
    private final EconomyManager economy;
    private final Random random = new Random();
    private final Map<ItemRarity, ForgeCost> costs = new EnumMap<>(ItemRarity.class);

    public ForgeManager(Plugin plugin, EconomyManager economy) {
        this.plugin = plugin;
        this.economy = economy;

        costs.put(ItemRarity.COMMUN, new ForgeCost(
                Map.of(Material.DIAMOND, 1, Material.ENDER_PEARL, 1), 100, 0.85));
        costs.put(ItemRarity.RARE, new ForgeCost(
                Map.of(Material.DIAMOND, 3, Material.EMERALD_BLOCK, 1), 300, 0.65));
        costs.put(ItemRarity.EPIQUE, new ForgeCost(
                Map.of(Material.DIAMOND, 5, Material.NETHERITE_INGOT, 1), 700, 0.45));
        costs.put(ItemRarity.LEGENDAIRE, new ForgeCost(
                Map.of(Material.NETHERITE_BLOCK, 1, Material.NETHER_STAR, 3), 1500, 0.25));
        // MYTHIQUE = palier maximum, pas de coût suivant.
    }

    public NamespacedKey levelKey() {
        return new NamespacedKey(plugin, "mythic_forge_level");
    }

    public int getForgeLevel(ItemStack stack) {
        if (stack == null || stack.getItemMeta() == null) return 0;
        Integer level = stack.getItemMeta().getPersistentDataContainer().get(levelKey(), PersistentDataType.INTEGER);
        return level == null ? 0 : level;
    }

    /** Rareté effective actuelle (base + niveau de forge, plafonnée). */
    public ItemRarity getEffectiveRarity(ItemStack stack, MythicItem definition) {
        int ordinal = Math.min(ItemRarity.values().length - 1, definition.getRarity().ordinal() + getForgeLevel(stack));
        return ItemRarity.values()[ordinal];
    }

    /** Coût pour passer au palier suivant, ou vide si l'objet est déjà au maximum. */
    public ForgeCost getCostFor(ItemRarity currentEffectiveRarity) {
        return costs.get(currentEffectiveRarity);
    }

    public enum Result { SUCCESS, FAILURE, MAX_LEVEL, MISSING_ITEM, MISSING_MATERIALS, MISSING_COINS }

    /**
     * Tente d'améliorer l'objet donné pour ce joueur. Les matériaux et les
     * pièces sont retirés de l'inventaire/solde du joueur AVANT le tirage,
     * puis consommés quel que soit le résultat.
     */
    public Result attemptUpgrade(Player player, ItemStack itemInSlot, MythicItem definition) {
        if (itemInSlot == null || definition == null) return Result.MISSING_ITEM;

        ItemRarity effective = getEffectiveRarity(itemInSlot, definition);
        ForgeCost cost = getCostFor(effective);
        if (cost == null) return Result.MAX_LEVEL;

        for (var entry : cost.materials().entrySet()) {
            if (!player.getInventory().containsAtLeast(new ItemStack(entry.getKey()), entry.getValue())) {
                return Result.MISSING_MATERIALS;
            }
        }
        if (!economy.has(player.getUniqueId(), cost.coins())) {
            return Result.MISSING_COINS;
        }

        for (var entry : cost.materials().entrySet()) {
            player.getInventory().removeItem(new ItemStack(entry.getKey(), entry.getValue()));
        }
        economy.withdraw(player.getUniqueId(), cost.coins());

        if (random.nextDouble() <= cost.successChance()) {
            int newLevel = getForgeLevel(itemInSlot) + 1;
            applyForgeLevel(itemInSlot, newLevel, definition);
            return Result.SUCCESS;
        }
        return Result.FAILURE;
    }

    /** Met à jour le niveau stocké + le nom/lore affichés pour refléter la nouvelle rareté. */
    private void applyForgeLevel(ItemStack stack, int newLevel, MythicItem definition) {
        ItemMeta meta = stack.getItemMeta();
        meta.getPersistentDataContainer().set(levelKey(), PersistentDataType.INTEGER, newLevel);

        int ordinal = Math.min(ItemRarity.values().length - 1, definition.getRarity().ordinal() + newLevel);
        ItemRarity newRarity = ItemRarity.values()[ordinal];

        // Nom : on retire un éventuel suffixe "+N" précédent puis on le rajoute si niveau > 0.
        String baseName = plainName(meta);
        Component displayName = Component.text(newLevel > 0 ? baseName + " +" + newLevel : baseName, newRarity.getColor())
                .decoration(TextDecoration.ITALIC, false);
        meta.displayName(displayName);

        // Lore : on remplace les 2 dernières lignes (ligne vide + "★ Rareté") par la nouvelle rareté.
        List<Component> lore = meta.lore();
        if (lore != null && lore.size() >= 2) {
            lore = new java.util.ArrayList<>(lore.subList(0, lore.size() - 2));
        } else {
            lore = lore == null ? new java.util.ArrayList<>() : new java.util.ArrayList<>(lore);
        }
        lore.add(Component.empty());
        lore.add(Component.text("★ " + newRarity.getLabel(), newRarity.getColor())
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);

        stack.setItemMeta(meta);
    }

    private String plainName(ItemMeta meta) {
        Component current = meta.displayName();
        if (current == null) return "Objet";
        String plain = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(current);
        return plain.replaceAll(" \\+\\d+$", "");
    }

    public String getMythicId(ItemStack stack) {
        return ItemIdentifier.getId(plugin, stack);
    }
}
