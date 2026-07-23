package com.merci.mythicsmp.economy;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Monnaie interne simple et indépendante de tout plugin d'économie externe
 * (pas de dépendance Vault). Les soldes sont chargés une fois au démarrage
 * et réécrits sur disque après chaque transaction — un peu plus d'IO que
 * l'idéal, mais ça garantit qu'on ne perd jamais d'argent sur un crash,
 * ce qui compte plus qu'un gain de performance ici.
 */
public class EconomyManager {

    private static final double DEFAULT_BALANCE = 100.0;

    private final Plugin plugin;
    private final File file;
    private final Map<UUID, Double> balances = new HashMap<>();

    public EconomyManager(Plugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "balances.yml");
        load();
    }

    public double getBalance(UUID player) {
        return balances.getOrDefault(player, DEFAULT_BALANCE);
    }

    public boolean withdraw(UUID player, double amount) {
        double current = getBalance(player);
        if (current < amount) return false;
        balances.put(player, current - amount);
        save();
        return true;
    }

    public void deposit(UUID player, double amount) {
        balances.put(player, getBalance(player) + amount);
        save();
    }

    /**
     * Classement (1 = le plus riche) parmi tout le monde ayant déjà eu une
     * transaction, plus les joueurs actuellement en ligne (même sans
     * transaction, pour qu'ils apparaissent avec leur solde par défaut).
     */
    public int getRank(UUID player) {
        List<UUID> sorted = snapshotKnownBalances().entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .map(Map.Entry::getKey)
                .toList();
        int index = sorted.indexOf(player);
        return index >= 0 ? index + 1 : sorted.size() + 1;
    }

    public int getKnownPlayerCount() {
        return snapshotKnownBalances().size();
    }

    private Map<UUID, Double> snapshotKnownBalances() {
        Map<UUID, Double> snapshot = new HashMap<>(balances);
        for (Player online : Bukkit.getOnlinePlayers()) {
            snapshot.putIfAbsent(online.getUniqueId(), DEFAULT_BALANCE);
        }
        return snapshot;
    }

    private void load() {
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String key : config.getKeys(false)) {
            try {
                balances.put(UUID.fromString(key), config.getDouble(key));
            } catch (IllegalArgumentException ignored) {
                // clé invalide dans le fichier, on l'ignore plutôt que de planter le chargement
            }
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, Double> entry : balances.entrySet()) {
            config.set(entry.getKey().toString(), entry.getValue());
        }
        try {
            plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Impossible de sauvegarder balances.yml", e);
        }
    }
}
