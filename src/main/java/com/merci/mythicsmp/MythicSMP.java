package com.merci.mythicsmp;

import com.merci.mythicsmp.auction.AuctionGuiManager;
import com.merci.mythicsmp.auction.AuctionManager;
import com.merci.mythicsmp.boss.BossManager;
import com.merci.mythicsmp.commands.AuctionOpenCommand;
import com.merci.mythicsmp.commands.AuctionSellCommand;
import com.merci.mythicsmp.commands.BalanceCommand;
import com.merci.mythicsmp.commands.BossSpawnCommand;
import com.merci.mythicsmp.commands.HelpCommand;
import com.merci.mythicsmp.commands.MythicGiveCommand;
import com.merci.mythicsmp.commands.MythicListCommand;
import com.merci.mythicsmp.commands.QuestListCommand;
import com.merci.mythicsmp.economy.EconomyManager;
import com.merci.mythicsmp.forge.ForgeManager;
import com.merci.mythicsmp.forge.ForgeRecipeRegistry;
import com.merci.mythicsmp.items.ItemRegistry;
import com.merci.mythicsmp.listeners.AuctionGuiListener;
import com.merci.mythicsmp.listeners.BossDeathListener;
import com.merci.mythicsmp.listeners.CombatEffectsListener;
import com.merci.mythicsmp.listeners.ForgeListener;
import com.merci.mythicsmp.listeners.GemFusionListener;
import com.merci.mythicsmp.listeners.PassiveEquipmentTask;
import com.merci.mythicsmp.listeners.PhoenixHeartListener;
import com.merci.mythicsmp.listeners.QuestProgressListener;
import com.merci.mythicsmp.listeners.QuestsGuiListener;
import com.merci.mythicsmp.listeners.RangedEffectsListener;
import com.merci.mythicsmp.listeners.SpearListener;
import com.merci.mythicsmp.listeners.ThrowableItemsListener;
import com.merci.mythicsmp.listeners.UtilityItemsListener;
import com.merci.mythicsmp.listeners.WeaponEffectListener;
import com.merci.mythicsmp.listeners.WitherEyeListener;
import com.merci.mythicsmp.quests.QuestGuiManager;
import com.merci.mythicsmp.quests.QuestManager;
import com.merci.mythicsmp.scoreboard.ScoreboardManager;
import com.merci.mythicsmp.scoreboard.ScoreboardTask;
import com.merci.mythicsmp.story.StoryManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Point d'entrée du plugin. Tout le câblage (registre -> listeners ->
 * commandes) se fait ici, une seule fois au démarrage.
 */
public final class MythicSMP extends JavaPlugin {

    private ItemRegistry itemRegistry;
    private EconomyManager economyManager;
    private AuctionManager auctionManager;
    private QuestManager questManager;
    private StoryManager storyManager;

    @Override
    public void onEnable() {
        this.itemRegistry = new ItemRegistry(this);
        this.economyManager = new EconomyManager(this);
        this.questManager = new QuestManager(this, economyManager);
        this.storyManager = new StoryManager(this, itemRegistry);

        var pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new SpearListener(this, itemRegistry), this);
        pluginManager.registerEvents(new WeaponEffectListener(this), this);
        pluginManager.registerEvents(new GemFusionListener(this, questManager, storyManager), this);
        pluginManager.registerEvents(new PhoenixHeartListener(this), this);
        pluginManager.registerEvents(new CombatEffectsListener(this, itemRegistry), this);
        pluginManager.registerEvents(new RangedEffectsListener(this), this);
        pluginManager.registerEvents(new ThrowableItemsListener(this), this);
        pluginManager.registerEvents(new UtilityItemsListener(this, itemRegistry), this);
        pluginManager.registerEvents(new WitherEyeListener(this), this);
        pluginManager.registerEvents(new QuestProgressListener(this, questManager, storyManager), this);

        ForgeRecipeRegistry forgeRecipes = new ForgeRecipeRegistry(itemRegistry);
        ForgeManager forgeManager = new ForgeManager(this, forgeRecipes, questManager, storyManager);
        pluginManager.registerEvents(new ForgeListener(forgeManager), this);

        BossManager bossManager = new BossManager(this, itemRegistry, storyManager);
        pluginManager.registerEvents(new BossDeathListener(bossManager), this);
        getCommand("mythicboss").setExecutor(new BossSpawnCommand(bossManager));

        this.auctionManager = new AuctionManager(this);
        AuctionGuiManager auctionGuiManager = new AuctionGuiManager(this, auctionManager);
        pluginManager.registerEvents(new AuctionGuiListener(
                auctionManager, auctionGuiManager, economyManager, questManager, storyManager), this);
        getCommand("mythicauction").setExecutor(new AuctionOpenCommand(auctionGuiManager));
        getCommand("mythicsell").setExecutor(new AuctionSellCommand(auctionManager));
        getCommand("mythicbalance").setExecutor(new BalanceCommand(economyManager));

        QuestGuiManager questGuiManager = new QuestGuiManager(this, questManager, storyManager);
        ScoreboardManager scoreboardManager = new ScoreboardManager(this, questManager, economyManager);
        pluginManager.registerEvents(scoreboardManager, this);
        scoreboardManager.updateAll();
        pluginManager.registerEvents(new QuestsGuiListener(questManager, storyManager, questGuiManager, scoreboardManager), this);
        getCommand("mythicquests").setExecutor(new QuestListCommand(questGuiManager));
        new ScoreboardTask(this, scoreboardManager).start();

        new PassiveEquipmentTask(this).start();

        getCommand("mythicgive").setExecutor(new MythicGiveCommand(itemRegistry));
        getCommand("mythiclist").setExecutor(new MythicListCommand(itemRegistry));
        getCommand("mythichelp").setExecutor(new HelpCommand());

        getLogger().info("MythicSMP activé — " + itemRegistry.all().size() + " objets chargés.");
    }

    @Override
    public void onDisable() {
        if (economyManager != null) economyManager.save();
        if (auctionManager != null) auctionManager.save();
        if (questManager != null) questManager.save();
        if (storyManager != null) storyManager.save();
        getLogger().info("MythicSMP désactivé.");
    }

    public ItemRegistry getItemRegistry() {
        return itemRegistry;
    }
}
