package com.merci.mythicsmp.systems.quests;

import com.merci.mythicsmp.economy.EconomyManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/** Construit l'inventaire des 3 quêtes journalières du joueur. */
public class QuestGUI {

    private final QuestManager quests;

    public QuestGUI(QuestManager quests) {
        this.quests = quests;
    }

    public Inventory create(Player player) {
        QuestHolder holder = new QuestHolder();
        Inventory inventory = Bukkit.createInventory(holder, 27, Component.text("Quêtes Journalières"));
        holder.setInventory(inventory);

        ItemStack pane = decorativePane();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, pane);
        }

        List<Quest> playerQuests = quests.getQuests(player.getUniqueId());
        for (int i = 0; i < QuestHolder.QUEST_SLOTS.length && i < playerQuests.size(); i++) {
            inventory.setItem(QuestHolder.QUEST_SLOTS[i], questItem(playerQuests.get(i)));
        }

        return inventory;
    }

    private ItemStack questItem(Quest quest) {
        Material material = switch (quest.getType()) {
            case TUER_MONSTRES -> Material.IRON_SWORD;
            case MINER -> Material.IRON_PICKAXE;
            case PECHER -> Material.FISHING_ROD;
            case VAINCRE_BOSS -> Material.WITHER_SKELETON_SKULL;
        };

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        NamedTextColor titleColor = quest.isClaimed() ? NamedTextColor.DARK_GRAY
                : quest.isComplete() ? NamedTextColor.GREEN : NamedTextColor.YELLOW;
        meta.displayName(Component.text(quest.getType().getLabel(), titleColor).decoration(TextDecoration.ITALIC, false));

        String status = quest.isClaimed() ? "Récompense réclamée"
                : quest.isComplete() ? "Terminée — clique pour réclamer !"
                : "En cours";

        meta.lore(List.of(
                Component.text("Progression : " + quest.getProgress() + " / " + quest.getTarget(), NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Récompense : " + EconomyManager.format(quest.getReward()), NamedTextColor.GOLD)
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text(status, titleColor).decoration(TextDecoration.ITALIC, false)
        ));

        if (quest.isComplete() && !quest.isClaimed()) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack decorativePane() {
        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();
        meta.displayName(Component.text(" "));
        pane.setItemMeta(meta);
        return pane;
    }
}
