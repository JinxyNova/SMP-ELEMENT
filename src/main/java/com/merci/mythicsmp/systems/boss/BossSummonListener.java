package com.merci.mythicsmp.systems.boss;

import com.merci.mythicsmp.items.Ids;
import com.merci.mythicsmp.utils.ItemIdentifier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Wither;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/** Gère l'invocation du boss via le totem, le suivi des dégâts et sa mort. */
public class BossSummonListener implements Listener {

    private final Plugin plugin;
    private final BossManager bossManager;

    public BossSummonListener(Plugin plugin, BossManager bossManager) {
        this.plugin = plugin;
        this.bossManager = bossManager;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;

        ItemStack item = event.getItem();
        String id = ItemIdentifier.getId(plugin, item);
        if (!Ids.TOTEM_INVOCATION_ROI.equals(id)) return;

        Player player = event.getPlayer();
        event.setCancelled(true);

        if (bossManager.isBossActive()) {
            player.sendMessage(Component.text("Le Roi Déchu est déjà invoqué quelque part.", NamedTextColor.RED));
            return;
        }
        long remaining = bossManager.getRemainingCooldownMillis();
        if (remaining > 0) {
            long minutes = (remaining / 1000) / 60 + 1;
            player.sendMessage(Component.text("Le Roi Déchu se repose encore " + minutes + " min.", NamedTextColor.RED));
            return;
        }

        Location location = event.getClickedBlock() != null
                ? event.getClickedBlock().getLocation().add(0.5, 1, 0.5)
                : player.getLocation();

        boolean summoned = bossManager.summon(location, player);
        if (summoned) {
            item.setAmount(item.getAmount() - 1);
            player.getWorld().getNearbyPlayers(location, 40).forEach(p ->
                    p.sendMessage(Component.text("⚠ Le Roi Déchu a été invoqué par " + player.getName() + " !", NamedTextColor.DARK_RED)));
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        Entity boss = event.getEntity();
        if (!(boss instanceof Wither)) return;
        if (!bossManager.isTrackedBoss(boss.getUniqueId())) return;

        if (event.getDamager() instanceof Player player) {
            bossManager.registerDamage(player);
        } else if (event.getDamager() instanceof Projectile projectile
                && projectile.getShooter() instanceof Player shooter) {
            bossManager.registerDamage(shooter);
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Wither)) return;
        if (!bossManager.isTrackedBoss(event.getEntity().getUniqueId())) return;

        var participants = bossManager.handleDefeat(event);
        var defeatedEvent = new BossDefeatedEvent(participants, event);
        plugin.getServer().getPluginManager().callEvent(defeatedEvent);
    }
}
