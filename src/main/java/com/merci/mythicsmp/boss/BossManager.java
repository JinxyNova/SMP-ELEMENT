package com.merci.mythicsmp.boss;

import com.merci.mythicsmp.items.ItemRarity;
import com.merci.mythicsmp.items.ItemRegistry;
import com.merci.mythicsmp.items.MythicItem;
import com.merci.mythicsmp.quests.QuestType;
import com.merci.mythicsmp.story.StoryManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Random;
import java.util.UUID;

/**
 * Un seul "Gardien Écarlate" peut être en vie à la fois (par instance de
 * plugin, tous mondes confondus) pour éviter qu'on en spam plusieurs et que
 * ça devienne ingérable. Le suivi (barre de vie, tâche de capacités) est
 * gardé ici plutôt que sur l'entité elle-même pour rester facile à nettoyer
 * à la mort du boss.
 */
public class BossManager {

    public static final double MAX_HEALTH = 200.0;
    public static final double ATTACK_DAMAGE = 12.0;

    private final Plugin plugin;
    private final ItemRegistry itemRegistry;
    private final StoryManager storyManager;
    private final NamespacedKey bossKey;
    private final Random random = new Random();

    private UUID activeBossId;
    private BossBar activeBossBar;
    private BossAbilityTask activeTask;

    public BossManager(Plugin plugin, ItemRegistry itemRegistry, StoryManager storyManager) {
        this.plugin = plugin;
        this.itemRegistry = itemRegistry;
        this.storyManager = storyManager;
        this.bossKey = new NamespacedKey(plugin, "mythicsmp_boss");
    }

    public NamespacedKey getBossKey() {
        return bossKey;
    }

    public boolean hasActiveBoss() {
        return activeBossId != null;
    }

    public String spawn(Location location) {
        if (hasActiveBoss()) {
            return "§cLe Gardien Écarlate est déjà en vie quelque part sur le serveur.";
        }

        World world = location.getWorld();
        WitherSkeleton boss = (WitherSkeleton) world.spawnEntity(location, EntityType.WITHER_SKELETON);
        boss.customName(Component.text("Le Gardien Écarlate", NamedTextColor.RED));
        boss.setCustomNameVisible(true);
        boss.getAttribute(Attribute.MAX_HEALTH).setBaseValue(MAX_HEALTH);
        boss.setHealth(MAX_HEALTH);
        boss.getAttribute(Attribute.ATTACK_DAMAGE).setBaseValue(ATTACK_DAMAGE);
        boss.getPersistentDataContainer().set(bossKey, PersistentDataType.BOOLEAN, true);
        boss.setShouldBurnInDay(false);
        boss.getEquipment().setItemInMainHand(new ItemStack(org.bukkit.Material.NETHERITE_SWORD));

        BossBar bar = plugin.getServer().createBossBar("Le Gardien Écarlate", BarColor.RED, BarStyle.SEGMENTED_10);
        bar.setProgress(1.0);

        activeBossId = boss.getUniqueId();
        activeBossBar = bar;
        activeTask = new BossAbilityTask(plugin, boss, bar);
        activeTask.start();

        plugin.getServer().broadcast(Component.text("Le Gardien Écarlate est apparu ! Prépare-toi.", NamedTextColor.DARK_RED));
        return "§aLe Gardien Écarlate a été invoqué.";
    }

    /** Appelé par BossDeathListener quand l'entité meurt. */
    public void handleDeath(LivingEntity entity, Player killer) {
        if (!entity.getUniqueId().equals(activeBossId)) return;

        if (activeTask != null) activeTask.cancel();
        if (activeBossBar != null) activeBossBar.removeAll();

        MythicItem loot = randomLoot();
        if (loot != null) {
            entity.getWorld().dropItem(entity.getLocation(), loot.build());
        }

        String killerName = killer != null ? killer.getName() : "quelqu'un";
        plugin.getServer().broadcast(Component.text(
                "Le Gardien Écarlate a été vaincu par " + killerName + " !", NamedTextColor.GOLD));

        if (killer != null) {
            storyManager.addProgress(killer.getUniqueId(), killer, QuestType.VAINCRE_GARDIEN_ECARLATE, 1);
        }

        activeBossId = null;
        activeBossBar = null;
        activeTask = null;
    }

    private MythicItem randomLoot() {
        var candidates = itemRegistry.all().values().stream()
                .filter(item -> item.getRarity() == ItemRarity.LEGENDAIRE || item.getRarity() == ItemRarity.MYTHIQUE)
                .toList();
        if (candidates.isEmpty()) return null;
        return candidates.get(random.nextInt(candidates.size()));
    }

    /** Utile pour BossDeathListener afin de vérifier rapidement si une entité est LE boss actif. */
    public boolean isTrackedBoss(UUID entityId) {
        return entityId.equals(activeBossId);
    }
}
