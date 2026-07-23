package com.merci.mythicsmp.story;

import com.merci.mythicsmp.items.ItemRegistry;
import com.merci.mythicsmp.items.MythicItem;
import com.merci.mythicsmp.quests.QuestType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Contrairement aux quêtes (plusieurs actives en parallèle), l'histoire est
 * strictement séquentielle : un joueur ne progresse que sur son chapitre
 * courant, les suivants restent verrouillés. Chaque hook du plugin
 * (BossManager, ForgeManager, GemFusionListener, AuctionGuiListener, et
 * QuestProgressListener pour les kills) appelle addProgress() avec le type
 * qui vient de se produire ; si ça ne correspond pas au chapitre courant du
 * joueur, l'appel ne fait rien — pas besoin de vérifier ailleurs.
 */
public class StoryManager {

    private final Plugin plugin;
    private final ItemRegistry itemRegistry;
    private final File file;

    // playerId -> index du chapitre courant (1-based, correspond à StoryChapter.order())
    private final Map<UUID, Integer> currentChapter = new HashMap<>();
    // playerId -> progression sur le chapitre courant
    private final Map<UUID, Integer> chapterProgress = new HashMap<>();
    // playerId -> chapitre courant prêt à être réclamé
    private final Map<UUID, Boolean> readyToClaim = new HashMap<>();

    public StoryManager(Plugin plugin, ItemRegistry itemRegistry) {
        this.plugin = plugin;
        this.itemRegistry = itemRegistry;
        this.file = new File(plugin.getDataFolder(), "story.yml");
        load();
    }

    public int getCurrentChapterOrder(UUID player) {
        return currentChapter.getOrDefault(player, 1);
    }

    public StoryChapter getCurrentChapter(UUID player) {
        int order = getCurrentChapterOrder(player);
        return StoryPool.CHAPTERS.stream().filter(c -> c.order() == order).findFirst().orElse(null);
    }

    public boolean isStoryComplete(UUID player) {
        return getCurrentChapterOrder(player) > StoryPool.CHAPTERS.size();
    }

    public int getProgress(UUID player) {
        return chapterProgress.getOrDefault(player, 0);
    }

    public boolean isReadyToClaim(UUID player) {
        return readyToClaim.getOrDefault(player, false);
    }

    /** Point d'entrée unique appelé par tous les hooks du plugin. */
    public void addProgress(UUID playerId, Player playerOrNull, QuestType type, int amount) {
        if (isStoryComplete(playerId) || isReadyToClaim(playerId)) return;

        StoryChapter chapter = getCurrentChapter(playerId);
        if (chapter == null || chapter.type() != type) return;

        int newProgress = chapterProgress.merge(playerId, amount, Integer::sum);
        if (newProgress >= chapter.targetAmount()) {
            readyToClaim.put(playerId, true);
            if (playerOrNull != null) {
                playerOrNull.sendMessage(Component.text(
                        "Chapitre prêt à réclamer : " + chapter.title(), NamedTextColor.LIGHT_PURPLE));
            }
        }
        save();
    }

    /** Appelé par le menu quand le joueur clique sur son chapitre prêt. Renvoie le message à afficher. */
    public String claim(Player player) {
        UUID uuid = player.getUniqueId();
        if (isStoryComplete(uuid)) return "§7Tu as déjà terminé toute l'histoire.";
        if (!isReadyToClaim(uuid)) return "§cCe chapitre n'est pas encore terminé.";

        StoryChapter chapter = getCurrentChapter(uuid);
        if (chapter == null) return "§cChapitre introuvable.";

        if (chapter.rewardItemId() != null) {
            MythicItem reward = itemRegistry.get(chapter.rewardItemId());
            if (reward != null) player.getInventory().addItem(reward.build());
        }

        currentChapter.put(uuid, chapter.order() + 1);
        chapterProgress.put(uuid, 0);
        readyToClaim.put(uuid, false);
        save();

        if (chapter.finalChapter()) {
            plugin.getServer().broadcast(Component.text(
                    player.getName() + " a terminé \"L'Héritage du Gardien Écarlate\" !", NamedTextColor.GOLD));
            return "§6Chapitre terminé — et avec lui, toute l'histoire ! Merci d'avoir joué.";
        }
        return "§aChapitre terminé : " + chapter.title() + " !";
    }

    private java.util.Set<UUID> knownPlayers() {
        java.util.Set<UUID> keys = new java.util.HashSet<>();
        keys.addAll(currentChapter.keySet());
        keys.addAll(chapterProgress.keySet());
        keys.addAll(readyToClaim.keySet());
        return keys;
    }

    private void load() {
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        if (!config.isConfigurationSection("players")) return;

        for (String uuidStr : config.getConfigurationSection("players").getKeys(false)) {
            UUID uuid = UUID.fromString(uuidStr);
            String base = "players." + uuidStr + ".";
            currentChapter.put(uuid, config.getInt(base + "chapter", 1));
            chapterProgress.put(uuid, config.getInt(base + "progress", 0));
            readyToClaim.put(uuid, config.getBoolean(base + "ready", false));
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (UUID uuid : knownPlayers()) {
            String base = "players." + uuid + ".";
            config.set(base + "chapter", currentChapter.getOrDefault(uuid, 1));
            config.set(base + "progress", chapterProgress.getOrDefault(uuid, 0));
            config.set(base + "ready", readyToClaim.getOrDefault(uuid, false));
        }
        try {
            plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Impossible de sauvegarder story.yml", e);
        }
    }
}
