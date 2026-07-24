package com.merci.mythicsmp.systems.boss;

import com.merci.mythicsmp.economy.EconomyManager;
import com.merci.mythicsmp.items.ItemRarity;
import com.merci.mythicsmp.items.ItemRegistry;
import com.merci.mythicsmp.items.MythicItem;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wither;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Gère le boss custom "Roi Déchu" : invocation, capacités périodiques,
 * un seul actif à la fois, cooldown global, et récompenses à la mort.
 */
public class BossManager {

    public static final long COOLDOWN_MILLIS = 30 * 60 * 1000L; // 30 minutes
    private static final double MAX_HEALTH = 400.0;

    private final Plugin plugin;
    private final EconomyManager economy;
    private final ItemRegistry registry;
    private final Random random = new Random();

    private UUID activeBossId;
    private BossBar bossBar;
    private BukkitTask abilityTask;
    private long lastDefeatOrSummon = 0L;
    private final List<UUID> damagers = new ArrayList<>();

    public BossManager(Plugin plugin, EconomyManager economy, ItemRegistry registry) {
        this.plugin = plugin;
        this.economy = economy;
        this.registry = registry;
    }

    public boolean isBossActive() {
        return activeBossId != null;
    }

    public long getRemainingCooldownMillis() {
        long elapsed = System.currentTimeMillis() - lastDefeatOrSummon;
        return Math.max(0, COOLDOWN_MILLIS - elapsed);
    }

    /** Invoque le boss à l'emplacement donné. Renvoie false si un boss est déjà actif ou en cooldown. */
    public boolean summon(Location location, Player summoner) {
        if (isBossActive()) return false;
        if (getRemainingCooldownMillis() > 0) return false;

        Wither wither = location.getWorld().spawn(location, Wither.class, w -> {
            w.customName(Component.text("Le Roi Déchu", NamedTextColor.DARK_RED));
            w.setCustomNameVisible(true);
            var maxHealthAttribute = w.getAttribute(Attribute.MAX_HEALTH);
            if (maxHealthAttribute != null) {
                maxHealthAttribute.setBaseValue(MAX_HEALTH);
            }
            w.setHealth(MAX_HEALTH);
        });

        activeBossId = wither.getUniqueId();
        damagers.clear();

        bossBar = BossBar.bossBar(Component.text("Le Roi Déchu", NamedTextColor.DARK_RED),
                1f, BossBar.Color.RED, BossBar.Overlay.NOTCHED_10);
        for (Player p : location.getWorld().getPlayers()) {
            p.showBossBar(bossBar);
        }

        location.getWorld().strikeLightningEffect(location);
        location.getWorld().playSound(location, Sound.ENTITY_WITHER_SPAWN, 2f, 1f);

        startAbilityTask(wither);
        return true;
    }

    private void startAbilityTask(Wither wither) {
        abilityTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            if (wither.isDead() || !wither.isValid()) {
                cancelAbilityTask();
                return;
            }
            updateBossBar(wither);
            triggerRandomAbility(wither);
        }, 100L, 100L); // toutes les 5 secondes
    }

    private void updateBossBar(Wither wither) {
        if (bossBar == null) return;
        var maxHealthAttribute = wither.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealthAttribute == null) return;
        double ratio = wither.getHealth() / maxHealthAttribute.getBaseValue();
        bossBar.progress((float) Math.max(0, Math.min(1, ratio)));
    }

    private void triggerRandomAbility(Wither wither) {
        int choice = random.nextInt(3);
        switch (choice) {
            case 0 -> shockwave(wither);
            case 1 -> summonMinions(wither);
            default -> targetedLightning(wither);
        }
    }

    private void shockwave(Wither wither) {
        Location center = wither.getLocation();
        center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.8f);
        for (var entity : center.getWorld().getNearbyEntities(center, 6, 6, 6)) {
            if (entity instanceof Player player) {
                var direction = player.getLocation().toVector().subtract(center.toVector()).normalize();
                player.setVelocity(direction.multiply(1.4).setY(0.5));
                damagers.add(player.getUniqueId());
            }
        }
    }

    private void summonMinions(Wither wither) {
        Location center = wither.getLocation();
        for (int i = 0; i < 3; i++) {
            Location spawnLoc = center.clone().add(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            Zombie zombie = center.getWorld().spawn(spawnLoc, Zombie.class);
            zombie.customName(Component.text("Sbire du Roi", NamedTextColor.RED));
            zombie.setCustomNameVisible(true);
        }
    }

    private void targetedLightning(Wither wither) {
        List<Player> nearby = new ArrayList<>();
        for (var entity : wither.getWorld().getNearbyEntities(wither.getLocation(), 20, 20, 20)) {
            if (entity instanceof Player player) nearby.add(player);
        }
        if (nearby.isEmpty()) return;
        Player target = nearby.get(random.nextInt(nearby.size()));
        target.getWorld().strikeLightning(target.getLocation());
        damagers.add(target.getUniqueId());
    }

    public void registerDamage(Player player) {
        if (!damagers.contains(player.getUniqueId())) {
            damagers.add(player.getUniqueId());
        }
    }

    public boolean isTrackedBoss(UUID entityId) {
        return entityId.equals(activeBossId);
    }

    /** À appeler quand l'entité boss meurt. Distribue les récompenses et remet le cooldown à zéro. */
    public List<Player> handleDefeat(EntityDeathEvent event) {
        cancelAbilityTask();
        if (bossBar != null) {
            for (Player p : event.getEntity().getWorld().getPlayers()) {
                p.hideBossBar(bossBar);
            }
        }

        List<Player> participants = new ArrayList<>();
        for (UUID id : damagers) {
            Player player = plugin.getServer().getPlayer(id);
            if (player != null) participants.add(player);
        }

        for (Player player : participants) {
            giveLoot(player);
        }

        activeBossId = null;
        bossBar = null;
        lastDefeatOrSummon = System.currentTimeMillis();
        damagers.clear();
        return participants;
    }

    private void giveLoot(Player player) {
        double coins = 500 + random.nextInt(500);
        economy.deposit(player.getUniqueId(), coins);
        player.sendMessage(Component.text("Tu as reçu " + EconomyManager.format(coins) + " pour ta participation.", NamedTextColor.GOLD));

        List<MythicItem> pool = new ArrayList<>();
        for (MythicItem item : registry.all().values()) {
            if (item.getRarity() == ItemRarity.LEGENDAIRE || item.getRarity() == ItemRarity.MYTHIQUE) {
                pool.add(item);
            }
        }
        if (!pool.isEmpty() && random.nextDouble() <= 0.5) {
            MythicItem drop = pool.get(random.nextInt(pool.size()));
            var leftover = player.getInventory().addItem(drop.createItemStack());
            leftover.values().forEach(item -> player.getWorld().dropItem(player.getLocation(), item));
            player.sendMessage(Component.text("Butin : " + drop.getName(), drop.getRarity().getColor()));
        }
    }

    private void cancelAbilityTask() {
        if (abilityTask != null) {
            abilityTask.cancel();
            abilityTask = null;
        }
    }

    public void shutdown() {
        cancelAbilityTask();
    }
}
