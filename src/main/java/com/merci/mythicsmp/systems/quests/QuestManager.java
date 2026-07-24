package com.merci.mythicsmp.systems.quests;

import com.merci.mythicsmp.economy.EconomyManager;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.logging.Level;

/**
 * 3 quêtes journalières aléatoires par joueur, régénérées à chaque nouveau
 * jour. La régénération est paresseuse : elle a lieu à la prochaine
 * consultation du joueur (getQuests), pas via une tâche planifiée — plus
 * simple et robuste aux redémarrages du serveur.
 */
public class QuestManager {

    private final Plugin plugin;
    private final EconomyManager economy;
    private final File file;
    private final Random random = new Random();

    private final Map<UUID, List<Quest>> playerQuests = new HashMap<>();
    private final Map<UUID, LocalDate> playerQuestDate = new HashMap<>();

    public QuestManager(Plugin plugin, EconomyManager economy) {
        this.plugin = plugin;
        this.economy = economy;
        this.file = new File(plugin.getDataFolder(), "quetes.yml");
        load();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String key : config.getKeys(false)) {
            try {
                UUID player = UUID.fromString(key);
                String dateStr = config.getString(key + ".date");
                if (dateStr == null) continue;
                LocalDate date = LocalDate.parse(dateStr);

                List<Quest> quests = new ArrayList<>();
                List<Map<?, ?>> raw = config.getMapList(key + ".quests");
                for (Map<?, ?> entry : raw) {
                    QuestType type = QuestType.valueOf((String) entry.get("type"));
                    int target = ((Number) entry.get("target")).intValue();
                    double reward = ((Number) entry.get("reward")).doubleValue();
                    Quest quest = new Quest(type, target, reward);
                    quest.setProgress(((Number) entry.get("progress")).intValue());
                    quest.setClaimed((boolean) entry.get("claimed"));
                    quests.add(quest);
                }
                playerQuests.put(player, quests);
                playerQuestDate.put(player, date);
            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Quêtes invalides ignorées pour " + key, e);
            }
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (var entry : playerQuests.entrySet()) {
            String key = entry.getKey().toString();
            config.set(key + ".date", playerQuestDate.get(entry.getKey()).toString());

            List<Map<String, Object>> raw = new ArrayList<>();
            for (Quest quest : entry.getValue()) {
                Map<String, Object> map = new HashMap<>();
                map.put("type", quest.getType().name());
                map.put("target", quest.getTarget());
                map.put("reward", quest.getReward());
                map.put("progress", quest.getProgress());
                map.put("claimed", quest.isClaimed());
                raw.add(map);
            }
            config.set(key + ".quests", raw);
        }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Impossible de sauvegarder quetes.yml", e);
        }
    }

    /** Renvoie les quêtes du jour pour ce joueur, en générant un nouveau lot si besoin. */
    public List<Quest> getQuests(UUID player) {
        LocalDate today = LocalDate.now();
        LocalDate stored = playerQuestDate.get(player);
        if (stored == null || !stored.equals(today) || !playerQuests.containsKey(player)) {
            List<Quest> fresh = generate();
            playerQuests.put(player, fresh);
            playerQuestDate.put(player, today);
            save();
        }
        return playerQuests.get(player);
    }

    private List<Quest> generate() {
        List<QuestType> types = new ArrayList<>(List.of(QuestType.values()));
        Collections.shuffle(types, random);

        List<Quest> quests = new ArrayList<>();
        for (int i = 0; i < 3 && i < types.size(); i++) {
            QuestType type = types.get(i);
            int span = Math.max(1, type.getMaxTarget() - type.getMinTarget() + 1);
            int target = type.getMinTarget() + random.nextInt(span);
            double reward = 50 + target * 5;
            quests.add(new Quest(type, target, reward));
        }
        return quests;
    }

    /** Ajoute de la progression sur toutes les quêtes actives du joueur correspondant à ce type. */
    public void addProgress(UUID player, QuestType type, int amount) {
        List<Quest> quests = getQuests(player);
        boolean changed = false;
        for (Quest quest : quests) {
            if (quest.getType() == type && !quest.isComplete()) {
                quest.addProgress(amount);
                changed = true;
            }
        }
        if (changed) save();
    }

    public boolean claim(UUID player, int index) {
        List<Quest> quests = getQuests(player);
        if (index < 0 || index >= quests.size()) return false;
        Quest quest = quests.get(index);
        if (!quest.isComplete() || quest.isClaimed()) return false;

        quest.markClaimed();
        economy.deposit(player, quest.getReward());
        save();
        return true;
    }
}
