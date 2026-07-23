package com.merci.mythicsmp.quests;

import com.merci.mythicsmp.economy.EconomyManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.UUID;

/**
 * Coordonne les deux rotations (journalière et hebdomadaire). Toute la
 * mécanique de rotation/progression/réclamation vit dans QuestTrack ;
 * cette classe ne fait que router vers la bonne instance et exposer une
 * API unique pour le reste du plugin (hooks + GUI).
 */
public class QuestManager {

    private final QuestTrack daily;
    private final QuestTrack weekly;

    public QuestManager(Plugin plugin, EconomyManager economyManager) {
        this.daily = new QuestTrack(plugin, economyManager, QuestPool.DAILY, 3,
                "quests_daily.yml", () -> LocalDate.now().toEpochDay(), "journalière");

        this.weekly = new QuestTrack(plugin, economyManager, QuestPool.WEEKLY, 2,
                "quests_weekly.yml", QuestManager::currentIsoWeekKey, "hebdomadaire");
    }

    private static long currentIsoWeekKey() {
        LocalDate now = LocalDate.now();
        int week = now.get(WeekFields.of(Locale.FRANCE).weekOfWeekBasedYear());
        int weekYear = now.get(WeekFields.of(Locale.FRANCE).weekBasedYear());
        return weekYear * 100L + week;
    }

    public QuestTrack getDaily() {
        return daily;
    }

    public QuestTrack getWeekly() {
        return weekly;
    }

    /** Fait progresser à la fois le suivi journalier ET hebdomadaire d'un coup (un kill compte pour les deux). */
    public void addProgress(Player player, QuestType type, int amount, Material relatedBlock) {
        daily.addProgress(player.getUniqueId(), player, type, amount, relatedBlock);
        weekly.addProgress(player.getUniqueId(), player, type, amount, relatedBlock);
    }

    /** Variante pour un joueur potentiellement hors ligne (ex: vendeur d'une enchère conclue). */
    public void addProgressOffline(UUID playerId, Player playerIfOnline, QuestType type, int amount) {
        daily.addProgress(playerId, playerIfOnline, type, amount, null);
        weekly.addProgress(playerId, playerIfOnline, type, amount, null);
    }

    public void save() {
        daily.save();
        weekly.save();
    }
}
