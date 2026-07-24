package com.merci.mythicsmp.economy;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Petite économie interne au plugin : "l'Or Brillant" (pas d'argent réel ni de
 * dépendance à Vault). Sert de monnaie commune à la Forge, au Marché et aux
 * récompenses de quêtes.
 *
 * Les soldes sont gardés en mémoire et sauvegardés dans data/economie.yml :
 *  - à chaque changement de solde (écriture peu fréquente, un joueur ne
 *    dépense/gagne pas d'Or Brillant en boucle serrée comme un bloc miné)
 *  - à la désactivation du plugin, par sécurité
 */
public class EconomyManager {

    private final Plugin plugin;
    private final File file;
    private final Map<UUID, Double> balances = new HashMap<>();

    public EconomyManager(Plugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "economie.yml");
        load();
    }

    private void load() {
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String key : config.getKeys(false)) {
            try {
                balances.put(UUID.fromString(key), config.getDouble(key));
            } catch (IllegalArgumentException ignored) {
                // clé invalide dans le fichier, on l'ignore plutôt que de crasher
            }
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, Double> entry : balances.entrySet()) {
            config.set(entry.getKey().toString(), entry.getValue());
        }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Impossible de sauvegarder economie.yml", e);
        }
    }

    public double getBalance(UUID player) {
        return balances.getOrDefault(player, 0.0);
    }

    public boolean has(UUID player, double amount) {
        return getBalance(player) >= amount;
    }

    public void deposit(UUID player, double amount) {
        if (amount <= 0) return;
        balances.merge(player, amount, Double::sum);
        save();
    }

    /** Retire le montant si possible. Renvoie false sans rien faire si le solde est insuffisant. */
    public boolean withdraw(UUID player, double amount) {
        if (amount <= 0) return true;
        if (!has(player, amount)) return false;
        balances.merge(player, -amount, Double::sum);
        save();
        return true;
    }

    public void setBalance(UUID player, double amount) {
        balances.put(player, Math.max(0, amount));
        save();
    }

    public static String format(double amount) {
        if (amount == Math.floor(amount)) {
            return (long) amount + " Or Brillant";
        }
        return String.format("%.2f Or Brillant", amount);
    }
}
