package com.merci.mythicsmp.systems.forge;

import com.merci.mythicsmp.economy.EconomyManager;
import com.merci.mythicsmp.items.ItemRarity;
import com.merci.mythicsmp.items.ItemRegistry;
import com.merci.mythicsmp.items.MythicItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.List;

/** Construit et rafraîchit l'inventaire de la Forge. */
public class ForgeGUI {

    private final ForgeManager forge;
    private final ItemRegistry registry;

    public ForgeGUI(ForgeManager forge, ItemRegistry registry) {
        this.forge = forge;
        this.registry = registry;
    }

    public Inventory create(Plugin plugin, ForgeHolder holder) {
        Inventory inventory = Bukkit.createInventory(holder, 27, Component.text("Forge d'Amélioration"));
        ItemStack pane = decorativePane();
        for (int i = 0; i < inventory.getSize(); i++) {
            if (i != ForgeHolder.INPUT_SLOT && i != ForgeHolder.CONFIRM_SLOT) {
                inventory.setItem(i, pane);
            }
        }
        inventory.setItem(ForgeHolder.CONFIRM_SLOT, infoButton(null));
        return inventory;
    }

    private ItemStack decorativePane() {
        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();
        meta.displayName(Component.text(" "));
        pane.setItemMeta(meta);
        return pane;
    }

    /** Reconstruit le bouton central avec le coût/chance en fonction de l'objet actuellement posé. */
    public ItemStack infoButton(ItemStack itemInSlot) {
        if (itemInSlot == null) {
            ItemStack button = new ItemStack(Material.BOOK);
            ItemMeta meta = button.getItemMeta();
            meta.displayName(Component.text("Pose un objet mythique à gauche", NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false));
            button.setItemMeta(meta);
            return button;
        }

        String id = forge.getMythicId(itemInSlot);
        MythicItem definition = id == null ? null : registry.get(id);
        if (definition == null) {
            ItemStack button = new ItemStack(Material.BARRIER);
            ItemMeta meta = button.getItemMeta();
            meta.displayName(Component.text("Cet objet n'est pas améliorable", NamedTextColor.RED)
                    .decoration(TextDecoration.ITALIC, false));
            button.setItemMeta(meta);
            return button;
        }

        ItemRarity effective = forge.getEffectiveRarity(itemInSlot, definition);
        ForgeCost cost = forge.getCostFor(effective);

        ItemStack button = new ItemStack(Material.ANVIL);
        ItemMeta meta = button.getItemMeta();

        if (cost == null) {
            meta.displayName(Component.text("Palier maximum atteint", NamedTextColor.GOLD)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(Component.text("Cet objet est déjà Mythique +4.", NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false)));
        } else {
            meta.displayName(Component.text("Clique pour forger", NamedTextColor.GREEN)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(
                    Component.text("Palier actuel : ", NamedTextColor.GRAY).append(Component.text(effective.getLabel(), effective.getColor()))
                            .decoration(TextDecoration.ITALIC, false),
                    Component.text("Coût : " + cost.materialsSummary(), NamedTextColor.GRAY)
                            .decoration(TextDecoration.ITALIC, false),
                    Component.text("+ " + EconomyManager.format(cost.coins()), NamedTextColor.GRAY)
                            .decoration(TextDecoration.ITALIC, false),
                    Component.text("Chance de réussite : " + Math.round(cost.successChance() * 100) + "%", NamedTextColor.YELLOW)
                            .decoration(TextDecoration.ITALIC, false),
                    Component.empty(),
                    Component.text("Les matériaux et l'Or Brillant sont consommés", NamedTextColor.DARK_GRAY)
                            .decoration(TextDecoration.ITALIC, false),
                    Component.text("même en cas d'échec.", NamedTextColor.DARK_GRAY)
                            .decoration(TextDecoration.ITALIC, false)
            ));
        }
        button.setItemMeta(meta);
        return button;
    }
}
