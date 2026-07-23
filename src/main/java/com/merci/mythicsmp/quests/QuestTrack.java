package com.merci.mythicsmp.quests;

import com.merci.mythicsmp.economy.EconomyManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongSupplier;
import java.util.logging.Level;

/**
 * Une "rotation" de quêtes : un pool, un nombre de quêtes actives à la fois,
 * une clé de rotation (jour ou semaine) qui détermine quand tout se
 * réinitialise. QuestManager en garde deux instances (journalière,
 * hebdomadaire) plutôt que de dupliquer cette classe — même mécanique,
 * seule la fréquence change.
 *
 * Fonctionnement en 2 temps (comme demandé) : une quête qui atteint son
 * objectif passe "prête à réclamer" mais ne verse la récompense que quand
 * le joueur clique dessus dans le menu (voir claim()) — la progression
 * seule ne paie pas automatiquement.
 */
public class QuestTrack {

    private final Plugin plugin;
    private final EconomyManager economyManager;
    private final List<QuestDefinition> pool;
    private final int quota;
    private final File file;
    private final LongSupplier rotationKeySupplier;
    private final String label;

    private long currentKey = Long.MIN_VALUE;
    private List<QuestDefinition> active = new ArrayList<>();

    private final Map<UUID, Map<String, Integer>> progress = new HashMap<>();
    private final Map<UUID, Set<String>> readyToClaim = new HashMap<>();
    private final Map<UUID, Set<String>> claimed = new HashMap<>();

    public QuestTrack(Plugin plugin, EconomyManager economyManager, List<QuestDefinition> pool,
                       int quota, String fileName, LongSupplier rotationKeySupplier, String label) {
        this.plugin = plugin;
        this.economyManager = economyManager;
        this.pool = pool;
        this.quota = quota;
        this.file = new File(plugin.getDataFolder(), fileName);
        this.rotationKeySupplier = rotationKeySupplier;
        this.label = label;
        load();
        rotateIfNeeded();
    }

    public List<QuestDefinition> getActive() {
        rotateIfNeeded();
        return active;
    }

    public int getProgress(UUID player, String questId) {
        return progress.getOrDefault(player, Map.of()).getOrDefault(questId, 0);
    }

    public boolean isReadyToClaim(UUID player, String questId) {
        return readyToClaim.getOrDefault(player, Set.of()).contains(questId);
    }

    public boolean isClaimed(UUID player, String questId) {
        return claimed.getOrDefault(player, Set.of()).contains(questId);
    }

    /** playerOrNull peut être absent (vendeur hors ligne au moment d'une vente conclue, par exemple). */
    public void addProgress(UUID playerId, Player playerOrNull, QuestType type, int amount, Material relatedBlock) {
        rotateIfNeeded();
        boolean changed = false;

        for (QuestDefinition quest : active) {
            if (quest.type() != type) continue;
            if (type == QuestType.MINER_BLOC && !quest.matchesMinedBlock(relatedBlock)) continue;
            if (isClaimed(playerId, quest.id()) || isReadyToClaim(playerId, quest.id())) continue;

            int newValue = progress.computeIfAbsent(playerId, k -> new HashMap<>())
                    .merge(quest.id(), amount, Integer::sum);
            changed = true;

            if (newValue >= quest.targetAmount()) {
                readyToClaim.computeIfAbsent(playerId, k -> new HashSet<>()).add(quest.id());
                if (playerOrNull != null) {
                    playerOrNull.sendMessage(Component.text(
                            "Quête " + label + " prête à réclamer : " + quest.description(),
                            NamedTextColor.YELLOW));
                }
            }
        }
        if (changed) save();
    }

    /** Renvoie un message de résultat ; ne verse la récompense que si la quête était bien prête. */
    public String claim(Player player, String questId) {
        rotateIfNeeded();
        UUID uuid = player.getUniqueId();

        QuestDefinition quest = active.stream().filter(q -> q.id().equals(questId)).findFirst().orElse(null);
        if (quest == null) return "§cCette quête n'est plus active.";
        if (isClaimed(uuid, questId)) return "§cDéjà réclamée.";
        if (!isReadyToClaim(uuid, questId)) return "§cPas encore terminée.";

        claimed.computeIfAbsent(uuid, k -> new HashSet<>()).add(questId);
        economyManager.deposit(uuid, quest.rewardCoins());
        save();
        return "§aRécompense réclamée : +" + (int) quest.rewardCoins() + " pièces.";
    }

    private void rotateIfNeeded() {
        long key = rotationKeySupplier.getAsLong();
        if (key == currentKey && !active.isEmpty()) return;

        currentKey = key;
        Random seeded = new Random(key);
        List<QuestDefinition> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled, seeded);
        active = shuffled.subList(0, Math.min(quota, shuffled.size()));

        progress.clear();
        readyToClaim.clear();
        claimed.clear();
        save();
    }

    private void load() {
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        currentKey = config.getLong("key", Long.MIN_VALUE);

        List<String> activeIds = config.getStringList("activeIds");
        active = pool.stream().filter(q -> activeIds.contains(q.id())).toList();

        if (config.isConfigurationSection("players")) {
            for (String uuidStr : config.getConfigurationSection("players").getKeys(false)) {
                UUID uuid = UUID.fromString(uuidStr);
                String base = "players." + uuidStr + ".";

                Map<String, Integer> playerProgress = new HashMap<>();
                if (config.isConfigurationSection(base + "progress")) {
                    for (String questId : config.getConfigurationSection(base + "progress").getKeys(false)) {
                        playerProgress.put(questId, config.getInt(base + "progress." + questId));
                    }
                }
                progress.put(uuid, playerProgress);
                readyToClaim.put(uuid, new HashSet<>(config.getStringList(base + "ready")));
                claimed.put(uuid, new HashSet<>(config.getStringList(base + "claimed")));
            }
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("key", currentKey);
        config.set("activeIds", active.stream().map(QuestDefinition::id).toList());

        for (UUID uuid : progressKeys()) {
            String base = "players." + uuid + ".";
            for (Map.Entry<String, Integer> entry : progress.getOrDefault(uuid, Map.of()).entrySet()) {
                config.set(base + "progress." + entry.getKey(), entry.getValue());
            }
            config.set(base + "ready", new ArrayList<>(readyToClaim.getOrDefault(uuid, Set.of())));
            config.set(base + "claimed", new ArrayList<>(claimed.getOrDefault(uuid, Set.of())));
        }

        try {
            plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Impossible de sauvegarder " + file.getName(), e);
        }
    }

    private Set<UUID> progressKeys() {
        Set<UUID> keys = new HashSet<>();
        keys.addAll(progress.keySet());
        keys.addAll(readyToClaim.keySet());
        keys.addAll(claimed.keySet());
        return keys;
    }
}
