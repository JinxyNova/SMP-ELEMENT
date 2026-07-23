package com.merci.mythicsmp.quests;

import com.merci.mythicsmp.gui.QuestsHolder;
import com.merci.mythicsmp.story.StoryChapter;
import com.merci.mythicsmp.story.StoryManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Construit l'affichage du menu unique qui regroupe quêtes journalières,
 * hebdomadaires et l'histoire — séparé du listener de clics pour la même
 * raison que AuctionGuiManager/AuctionGuiListener : dessiner et réagir sont
 * deux responsabilités différentes.
 */
public class QuestGuiManager {

    private final Plugin plugin;
    private final QuestManager questManager;
    private final StoryManager storyManager;

    public QuestGuiManager(Plugin plugin, QuestManager questManager, StoryManager storyManager) {
        this.plugin = plugin;
        this.questManager = questManager;
        this.storyManager = storyManager;
    }

    public void open(Player player) {
        QuestsHolder holder = new QuestsHolder();
        Inventory inventory = plugin.getServer().createInventory(holder, 45,
                Component.text("Quêtes & Histoire", NamedTextColor.DARK_PURPLE));
        holder.setInventory(inventory);
        render(holder, player.getUniqueId());
        player.openInventory(inventory);
    }

    public void render(QuestsHolder holder, UUID playerId) {
        Inventory inventory = holder.getInventory();
        inventory.clear();
        holder.clearMapping();

        fillBackground(inventory);
        renderHeader(inventory, 1, "§e§lQuêtes Journalières");
        renderTrack(holder, inventory, questManager.getDaily(), QuestsHolder.DAILY_SLOTS, QuestsHolder.SlotKind.DAILY, playerId);

        renderHeader(inventory, 18, "§b§lQuêtes Hebdomadaires");
        renderTrack(holder, inventory, questManager.getWeekly(), QuestsHolder.WEEKLY_SLOTS, QuestsHolder.SlotKind.WEEKLY, playerId);

        renderHeader(inventory, 29, "§d§lHistoire : L'Héritage du Gardien Écarlate");
        renderStory(holder, inventory, playerId);
    }

    private void renderTrack(QuestsHolder holder, Inventory inventory, QuestTrack track, int[] slots,
                              QuestsHolder.SlotKind kind, UUID playerId) {
        List<QuestDefinition> active = track.getActive();
        for (int i = 0; i < slots.length; i++) {
            if (i >= active.size()) continue;
            QuestDefinition quest = active.get(i);

            boolean claimed = track.isClaimed(playerId, quest.id());
            boolean ready = track.isReadyToClaim(playerId, quest.id());
            int progress = Math.min(track.getProgress(playerId, quest.id()), quest.targetAmount());

            inventory.setItem(slots[i], buildQuestItem(quest.description(), progress, quest.targetAmount(),
                    (int) quest.rewardCoins(), claimed, ready));
            holder.mapSlot(slots[i], kind, quest.id());
        }
    }

    private void renderStory(QuestsHolder holder, Inventory inventory, UUID playerId) {
        if (storyManager.isStoryComplete(playerId)) {
            inventory.setItem(QuestsHolder.STORY_SLOT, namedItem(Material.NETHER_STAR,
                    "§6§lHistoire terminée", List.of("§7Tu as vécu \"L'Héritage", "§7du Gardien Écarlate\" jusqu'au bout.")));
            return;
        }

        StoryChapter chapter = storyManager.getCurrentChapter(playerId);
        if (chapter == null) return;

        boolean ready = storyManager.isReadyToClaim(playerId);
        int progress = Math.min(storyManager.getProgress(playerId), chapter.targetAmount());

        List<String> lore = new ArrayList<>();
        lore.add("§7Chapitre " + chapter.order() + "/6");
        lore.add("§7" + chapter.description());
        lore.add("");
        lore.add(ready ? "§a✔ Terminé — clique pour réclamer !" : "§7Progression : " + progress + "/" + chapter.targetAmount());
        if (chapter.rewardItemId() != null) {
            lore.add("§7Récompense : un objet mythique");
        }

        Material material = ready ? Material.NETHER_STAR : Material.BOOK;
        inventory.setItem(QuestsHolder.STORY_SLOT, namedItem(material, (ready ? "§d§l" : "§5§l") + chapter.title(), lore));
        holder.mapSlot(QuestsHolder.STORY_SLOT, QuestsHolder.SlotKind.STORY, chapter.id());
    }

    private ItemStack buildQuestItem(String description, int progress, int target, int rewardCoins,
                                      boolean claimed, boolean ready) {
        Material material = claimed ? Material.GRAY_DYE : ready ? Material.LIME_DYE : Material.PAPER;
        String name = claimed ? "§7" + description : ready ? "§a" + description : "§e" + description;

        List<String> lore = new ArrayList<>();
        if (claimed) {
            lore.add("§7Déjà réclamée.");
        } else if (ready) {
            lore.add("§a✔ Terminée — clique pour réclamer !");
        } else {
            lore.add("§7Progression : " + progress + "/" + target);
        }
        lore.add("§7Récompense : " + rewardCoins + " pièces");

        return namedItem(material, name, lore);
    }

    private void renderHeader(Inventory inventory, int slot, String title) {
        inventory.setItem(slot, namedItem(Material.YELLOW_STAINED_GLASS_PANE, title, List.of()));
    }

    private void fillBackground(Inventory inventory) {
        ItemStack pane = namedItem(Material.BLACK_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, pane);
        }
    }

    private ItemStack namedItem(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        LegacyComponentSerializer legacy = LegacyComponentSerializer.legacySection();
        meta.displayName(legacy.deserialize(name).decoration(TextDecoration.ITALIC, false));
        List<Component> loreComponents = lore.stream()
                .map(line -> legacy.deserialize(line).decoration(TextDecoration.ITALIC, false))
                .toList();
        meta.lore(loreComponents);
        stack.setItemMeta(meta);
        return stack;
    }
}
