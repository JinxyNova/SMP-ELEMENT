package com.merci.mythicsmp.systems.quests;

import com.merci.mythicsmp.systems.boss.BossDefeatedEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.block.Block;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerFishEvent;

/**
 * Fait progresser les quêtes journalières via les événements du jeu, et
 * gère la réclamation des récompenses dans la GUI.
 */
public class QuestListener implements Listener {

    private final QuestManager quests;
    private final QuestGUI gui;

    public QuestListener(QuestManager quests, QuestGUI gui) {
        this.quests = quests;
        this.gui = gui;
    }

    @EventHandler
    public void onMonsterKill(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Monster)) return;
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;
        quests.addProgress(killer.getUniqueId(), QuestType.TUER_MONSTRES, 1);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        String name = block.getType().name();
        if (!name.contains("ORE") && !name.contains("STONE") && !name.contains("DEEPSLATE")) return;
        quests.addProgress(event.getPlayer().getUniqueId(), QuestType.MINER, 1);
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        quests.addProgress(event.getPlayer().getUniqueId(), QuestType.PECHER, 1);
    }

    @EventHandler
    public void onBossDefeated(BossDefeatedEvent event) {
        for (Player player : event.getParticipants()) {
            quests.addProgress(player.getUniqueId(), QuestType.VAINCRE_BOSS, 1);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof QuestHolder)) return;
        event.setCancelled(true);

        boolean clickedTop = event.getClickedInventory() != null && event.getClickedInventory().equals(event.getInventory());
        if (!clickedTop) return;

        Player player = (Player) event.getWhoClicked();
        int index = indexOf(event.getSlot());
        if (index < 0) return;

        boolean claimed = quests.claim(player.getUniqueId(), index);
        if (claimed) {
            player.sendMessage(Component.text("Récompense de quête réclamée !", NamedTextColor.GREEN));
            player.openInventory(gui.create(player));
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof QuestHolder) {
            event.setCancelled(true);
        }
    }

    private int indexOf(int slot) {
        for (int i = 0; i < QuestHolder.QUEST_SLOTS.length; i++) {
            if (QuestHolder.QUEST_SLOTS[i] == slot) return i;
        }
        return -1;
    }
}
