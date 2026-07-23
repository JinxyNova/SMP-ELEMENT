package com.merci.mythicsmp.listeners;

import com.merci.mythicsmp.gui.QuestsHolder;
import com.merci.mythicsmp.quests.QuestGuiManager;
import com.merci.mythicsmp.quests.QuestManager;
import com.merci.mythicsmp.scoreboard.ScoreboardManager;
import com.merci.mythicsmp.story.StoryManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class QuestsGuiListener implements Listener {

    private final QuestManager questManager;
    private final StoryManager storyManager;
    private final QuestGuiManager guiManager;
    private final ScoreboardManager scoreboardManager;

    public QuestsGuiListener(QuestManager questManager, StoryManager storyManager, QuestGuiManager guiManager,
                              ScoreboardManager scoreboardManager) {
        this.questManager = questManager;
        this.storyManager = storyManager;
        this.guiManager = guiManager;
        this.scoreboardManager = scoreboardManager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof QuestsHolder holder)) return;
        event.setCancelled(true); // menu en lecture seule, rien n'en sort par drag/shift-click

        if (!(event.getWhoClicked() instanceof Player player)) return;

        QuestsHolder.SlotRef ref = holder.getSlotRef(event.getRawSlot());
        if (ref == null) return;

        String message = switch (ref.kind()) {
            case DAILY -> questManager.getDaily().claim(player, ref.questId());
            case WEEKLY -> questManager.getWeekly().claim(player, ref.questId());
            case STORY -> storyManager.claim(player);
        };

        player.sendMessage(message);
        guiManager.render(holder, player.getUniqueId());
        scoreboardManager.update(player);
    }
}
