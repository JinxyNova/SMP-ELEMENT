package com.merci.mythicsmp;

import com.merci.mythicsmp.economy.EconomyCommand;
import com.merci.mythicsmp.economy.EconomyManager;
import com.merci.mythicsmp.items.ItemGiveCommand;
import com.merci.mythicsmp.items.ItemRegistry;
import com.merci.mythicsmp.systems.boss.BossManager;
import com.merci.mythicsmp.systems.boss.BossSummonListener;
import com.merci.mythicsmp.systems.forge.ForgeCommand;
import com.merci.mythicsmp.systems.forge.ForgeGUI;
import com.merci.mythicsmp.systems.forge.ForgeListener;
import com.merci.mythicsmp.systems.forge.ForgeManager;
import com.merci.mythicsmp.systems.market.MarketCommand;
import com.merci.mythicsmp.systems.market.MarketGUI;
import com.merci.mythicsmp.systems.market.MarketListener;
import com.merci.mythicsmp.systems.market.MarketManager;
import com.merci.mythicsmp.systems.quests.QuestCommand;
import com.merci.mythicsmp.systems.quests.QuestGUI;
import com.merci.mythicsmp.systems.quests.QuestListener;
import com.merci.mythicsmp.systems.quests.QuestManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Point d'entrée du plugin. Instancie et câble les 4 systèmes :
 * Économie (socle commun), Forge, Boss custom, Marché, Quêtes.
 */
public class MythicSMP extends JavaPlugin {

    private EconomyManager economyManager;
    private ItemRegistry itemRegistry;

    private ForgeManager forgeManager;
    private ForgeGUI forgeGUI;

    private BossManager bossManager;

    private MarketManager marketManager;
    private MarketGUI marketGUI;

    private QuestManager questManager;
    private QuestGUI questGUI;

    @Override
    public void onEnable() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        // --- Socle : économie et registre d'objets ---
        this.economyManager = new EconomyManager(this);
        this.itemRegistry = new ItemRegistry(this);

        // --- Forge d'amélioration ---
        this.forgeManager = new ForgeManager(this, economyManager);
        this.forgeGUI = new ForgeGUI(forgeManager, itemRegistry);
        getServer().getPluginManager().registerEvents(
                new ForgeListener(this, forgeManager, forgeGUI, itemRegistry), this);

        // --- Boss custom "Roi Déchu" ---
        this.bossManager = new BossManager(this, economyManager, itemRegistry);
        getServer().getPluginManager().registerEvents(
                new BossSummonListener(this, bossManager), this);

        // --- Marché entre joueurs ---
        this.marketManager = new MarketManager(this);
        this.marketGUI = new MarketGUI(marketManager);
        getServer().getPluginManager().registerEvents(
                new MarketListener(marketManager, marketGUI, economyManager), this);

        // --- Quêtes journalières ---
        this.questManager = new QuestManager(this, economyManager);
        this.questGUI = new QuestGUI(questManager);
        getServer().getPluginManager().registerEvents(
                new QuestListener(questManager, questGUI), this);

        // --- Commandes ---
        getCommand("mythicsolde").setExecutor(new EconomyCommand(economyManager));
        getCommand("mythicargent").setExecutor(new EconomyCommand(economyManager));
        getCommand("mythicforge").setExecutor(new ForgeCommand(this, forgeGUI));

        MarketCommand marketCommand = new MarketCommand(marketManager, marketGUI);
        getCommand("marche").setExecutor(marketCommand);
        getCommand("marchevendre").setExecutor(marketCommand);
        getCommand("marcheretirer").setExecutor(marketCommand);

        getCommand("mythicquetes").setExecutor(new QuestCommand(questGUI));
        getCommand("mythicitem").setExecutor(new ItemGiveCommand(itemRegistry));

        getLogger().info("MythicSMP activé — économie, forge, boss, marché et quêtes prêts.");
    }

    @Override
    public void onDisable() {
        if (economyManager != null) economyManager.save();
        if (marketManager != null) marketManager.save();
        if (questManager != null) questManager.save();
        if (bossManager != null) bossManager.shutdown();

        getLogger().info("MythicSMP désactivé — données sauvegardées.");
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public ItemRegistry getItemRegistry() {
        return itemRegistry;
    }

    public BossManager getBossManager() {
        return bossManager;
    }
}
