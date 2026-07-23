package com.merci.mythicsmp.scoreboard;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Rafraîchit le tableau de bord toutes les 5 secondes (100 ticks) : le
 * temps de jeu et les quêtes changent en continu, pas besoin d'un refresh
 * plus fréquent que ça pour un simple affichage latéral.
 */
public class ScoreboardTask extends BukkitRunnable {

    private final Plugin plugin;
    private final ScoreboardManager scoreboardManager;

    public ScoreboardTask(Plugin plugin, ScoreboardManager scoreboardManager) {
        this.plugin = plugin;
        this.scoreboardManager = scoreboardManager;
    }

    public void start() {
        runTaskTimer(plugin, 0L, 100L);
    }

    @Override
    public void run() {
        scoreboardManager.updateAll();
    }
}
