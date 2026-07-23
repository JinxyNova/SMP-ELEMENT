package com.merci.mythicsmp.scoreboard;

import com.merci.mythicsmp.economy.EconomyManager;
import com.merci.mythicsmp.quests.QuestDefinition;
import com.merci.mythicsmp.quests.QuestManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import io.papermc.paper.scoreboard.numbers.NumberFormat;

import java.util.ArrayList;
import java.util.List;

/**
 * Un tableau de bord latéral par joueur (pas un menu cliquable) affichant
 * son niveau, son temps de jeu et l'avancement de ses quêtes du jour.
 * S'appuie sur Score#customName/#numberFormat(blank) — l'entry technique
 * de chaque ligne (l'ancienne "clé" du score) n'a donc plus besoin d'être
 * un texte lisible ni unique visuellement, juste unique techniquement.
 */
public class ScoreboardManager implements Listener {

    private static final String OBJECTIVE_ID = "mythicsmp_side";
    private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacySection();

    private final Plugin plugin;
    private final QuestManager questManager;
    private final EconomyManager economyManager;

    public ScoreboardManager(Plugin plugin, QuestManager questManager, EconomyManager economyManager) {
        this.plugin = plugin;
        this.questManager = questManager;
        this.economyManager = economyManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        update(event.getPlayer());
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            update(player);
        }
    }

    public void update(Player player) {
        try {
            renderScoreboard(player);
        } catch (Exception e) {
            plugin.getLogger().log(java.util.logging.Level.WARNING,
                    "Impossible d'afficher le scoreboard pour " + player.getName(), e);
        }
    }

    private void renderScoreboard(Player player) {
        Scoreboard board = player.getScoreboard();
        Objective objective = board.getObjective(OBJECTIVE_ID);

        if (objective == null || board == Bukkit.getScoreboardManager().getMainScoreboard()) {
            board = Bukkit.getScoreboardManager().getNewScoreboard();
            objective = board.registerNewObjective(OBJECTIVE_ID, Criteria.DUMMY,
                    legacy.deserialize("§6§l✦ MythicSMP ✦"));
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            player.setScoreboard(board);
        }

        for (String entry : new ArrayList<>(board.getEntries())) {
            board.resetScores(entry);
        }

        List<String> lines = buildLines(player);
        int score = lines.size();
        for (int i = 0; i < lines.size(); i++) {
            Score line = objective.getScore("ligne_" + i);
            line.customName(legacy.deserialize(lines.get(i)));
            line.numberFormat(NumberFormat.blank());
            line.setScore(score--);
        }
    }

    private List<String> buildLines(Player player) {
        List<String> lines = new ArrayList<>();
        lines.add(" ");
        lines.add("§7Niveau : §f" + player.getLevel());
        lines.add("§7Temps de jeu : §f" + formatPlaytime(player));
        lines.add("§7Solde : §f" + (int) economyManager.getBalance(player.getUniqueId()) + " pièces");
        lines.add("§7Classement : §f#" + economyManager.getRank(player.getUniqueId())
                + "§7/" + economyManager.getKnownPlayerCount());
        lines.add("  ");
        lines.add("§e§lQuêtes du jour");

        for (QuestDefinition quest : questManager.getDaily().getActive()) {
            boolean claimed = questManager.getDaily().isClaimed(player.getUniqueId(), quest.id());
            boolean ready = questManager.getDaily().isReadyToClaim(player.getUniqueId(), quest.id());
            String mark = claimed ? "§8✔" : ready ? "§a✔" : "§7☐";
            lines.add(mark + " §7" + shorten(quest.description()));
        }
        return lines;
    }

    private String shorten(String text) {
        return text.length() > 28 ? text.substring(0, 27) + "…" : text;
    }

    private String formatPlaytime(Player player) {
        int ticks = player.getStatistic(Statistic.PLAY_ONE_MINUTE);
        long totalMinutes = ticks / 20 / 60;
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        return hours + "h " + minutes + "min";
    }
}
