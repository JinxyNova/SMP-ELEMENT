package com.merci.mythicsmp.boss;

import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Random;

/**
 * Tourne toutes les 60 ticks (3s) tant que le boss est vivant : met à jour
 * la barre de vie pour les joueurs proches, et déclenche une capacité
 * spéciale de temps en temps pour que le combat ne soit pas juste "taper
 * jusqu'à ce que ça meure".
 */
public class BossAbilityTask extends BukkitRunnable {

    private static final double TRACK_RADIUS = 40;
    private static final double LIGHTNING_CHANCE = 0.25;
    private static final double SUMMON_CHANCE = 0.15;

    private final Plugin plugin;
    private final LivingEntity boss;
    private final BossBar bar;
    private final Random random = new Random();

    public BossAbilityTask(Plugin plugin, LivingEntity boss, BossBar bar) {
        this.plugin = plugin;
        this.boss = boss;
        this.bar = bar;
    }

    public void start() {
        runTaskTimer(plugin, 0L, 60L);
    }

    @Override
    public void run() {
        if (boss.isDead() || !boss.isValid()) {
            bar.removeAll();
            cancel();
            return;
        }

        updateBossBar();
        maybeUseAbility();
    }

    private void updateBossBar() {
        double max = boss.getAttribute(Attribute.MAX_HEALTH).getValue();
        bar.setProgress(Math.max(0.0, Math.min(1.0, boss.getHealth() / max)));

        List<Player> nearby = boss.getNearbyEntities(TRACK_RADIUS, TRACK_RADIUS, TRACK_RADIUS).stream()
                .filter(entity -> entity instanceof Player)
                .map(entity -> (Player) entity)
                .toList();

        for (Player player : bar.getPlayers()) {
            if (!nearby.contains(player)) bar.removePlayer(player);
        }
        for (Player player : nearby) {
            bar.addPlayer(player);
        }
    }

    private void maybeUseAbility() {
        List<Player> targets = bar.getPlayers();
        if (targets.isEmpty()) return;

        double roll = random.nextDouble();
        if (roll < LIGHTNING_CHANCE) {
            Player target = targets.get(random.nextInt(targets.size()));
            target.getWorld().strikeLightning(target.getLocation());
            boss.getWorld().playSound(boss.getLocation(), org.bukkit.Sound.ENTITY_WITHER_SHOOT, 1f, 0.6f);
        } else if (roll < LIGHTNING_CHANCE + SUMMON_CHANCE) {
            summonMinions();
        }
    }

    private void summonMinions() {
        Location center = boss.getLocation();
        for (int i = 0; i < 2; i++) {
            Location spawnAt = center.clone().add(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            boss.getWorld().spawnEntity(spawnAt, EntityType.ZOMBIFIED_PIGLIN);
        }
        boss.playEffect(EntityEffect.HURT);
    }
}
