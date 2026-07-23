package com.merci.mythicsmp.listeners;

import com.merci.mythicsmp.items.Ids;
import com.merci.mythicsmp.items.ItemRarity;
import com.merci.mythicsmp.items.ItemRegistry;
import com.merci.mythicsmp.items.MythicItem;
import com.merci.mythicsmp.utils.ItemIdentifier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Regroupe les objets à usage "clic droit -> effet ponctuel" qui n'ont pas
 * besoin d'un listener dédié à eux seuls. Le Sac de Rangement est stocké en
 * mémoire (voir note dans README : ça ne survit pas à un redémarrage tant
 * qu'on n'a pas branché une vraie sauvegarde).
 */
public class UtilityItemsListener implements Listener {

    private final Plugin plugin;
    private final ItemRegistry registry;
    private final Random random = new Random();

    private final Map<UUID, Location> teleportAnchors = new HashMap<>();
    private final Map<UUID, Inventory> personalStorage = new HashMap<>();

    public UtilityItemsListener(Plugin plugin, ItemRegistry registry) {
        this.plugin = plugin;
        this.registry = registry;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!event.getAction().isRightClick()) return;

        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        String id = ItemIdentifier.getId(plugin, hand);
        if (id == null) return;

        switch (id) {
            case Ids.ANCRE_TELEPORTATION -> handleAnchor(player);
            case Ids.BOUSSOLE_TRESOR -> handleTreasureCompass(player);
            case Ids.GRAPPIN -> handleGrapple(player);
            case Ids.FRAGMENT_ETOILE -> handleStarFragment(player, hand);
            case Ids.SAC_RANGEMENT -> handleStorageBag(player);
            default -> { return; }
        }
        event.setCancelled(true);
    }

    @EventHandler
    public void onBanishStaffHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (!(event.getEntity() instanceof Player target)) return;
        if (!ItemIdentifier.hasId(plugin, player.getInventory().getItemInMainHand(), Ids.BATON_TELEPORTATION_ENNEMI)) return;

        Location base = target.getLocation();
        Location destination = base.clone().add(
                random.nextInt(21) - 10, 0, random.nextInt(21) - 10);
        destination.setY(target.getWorld().getHighestBlockYAt(destination) + 1);
        target.teleport(destination);
        target.getWorld().spawnParticle(org.bukkit.Particle.PORTAL, base, 40, 0.5, 1, 0.5, 0.1);
        event.setDamage(0);
    }

    private void handleAnchor(Player player) {
        if (player.isSneaking()) {
            teleportAnchors.put(player.getUniqueId(), player.getLocation());
            player.sendMessage(Component.text("Point de retour posé ici.", NamedTextColor.AQUA));
            return;
        }
        Location anchor = teleportAnchors.get(player.getUniqueId());
        if (anchor == null) {
            player.sendMessage(Component.text("Aucun point de retour posé (sneak + clic droit pour en poser un).", NamedTextColor.RED));
            return;
        }
        player.teleport(anchor);
        player.getWorld().spawnParticle(org.bukkit.Particle.PORTAL, anchor, 30, 0.4, 0.8, 0.4, 0.1);
    }

    private void handleTreasureCompass(Player player) {
        // Cherche la structure la plus proche parmi quelques types courants.
        org.bukkit.generator.structure.Structure[] toCheck = {
                org.bukkit.generator.structure.Structure.VILLAGE_PLAINS,
                org.bukkit.generator.structure.Structure.STRONGHOLD,
                org.bukkit.generator.structure.Structure.MONUMENT,
                org.bukkit.generator.structure.Structure.SHIPWRECK
        };
        Location closest = null;
        for (org.bukkit.generator.structure.Structure structure : toCheck) {
            var result = player.getWorld().locateNearestStructure(player.getLocation(), structure, 200, false);
            if (result != null) {
                Location loc = result.getLocation();
                if (closest == null || loc.distanceSquared(player.getLocation()) < closest.distanceSquared(player.getLocation())) {
                    closest = loc;
                }
            }
        }
        if (closest == null) {
            player.sendMessage(Component.text("Aucune structure connue à proximité.", NamedTextColor.RED));
            return;
        }
        player.setCompassTarget(closest);
        player.sendMessage(Component.text("La boussole pointe vers la structure la plus proche.", NamedTextColor.GREEN));
    }

    private void handleGrapple(Player player) {
        var target = player.getTargetBlockExact(30);
        Location destination = target != null ? target.getLocation().add(0.5, 1, 0.5) : null;
        if (destination == null) {
            player.sendMessage(Component.text("Rien à accrocher dans cette direction.", NamedTextColor.RED));
            return;
        }
        org.bukkit.util.Vector direction = destination.toVector().subtract(player.getLocation().toVector());
        double distance = direction.length();
        direction.normalize().multiply(Math.min(distance, 3.0));
        player.setVelocity(direction.setY(Math.max(direction.getY(), 0.3)));
        player.getWorld().spawnParticle(org.bukkit.Particle.CRIT, player.getLocation(), 10, 0.2, 0.2, 0.2, 0.05);
    }

    private void handleStarFragment(Player player, ItemStack fragment) {
        var legendaries = registry.all().values().stream()
                .filter(item -> item.getRarity() == ItemRarity.LEGENDAIRE)
                .toList();
        if (legendaries.isEmpty()) {
            player.sendMessage(Component.text("Aucun objet légendaire enregistré pour l'instant.", NamedTextColor.RED));
            return;
        }
        MythicItem reward = legendaries.get(random.nextInt(legendaries.size()));
        player.getInventory().addItem(reward.build());
        fragment.setAmount(fragment.getAmount() - 1);
        player.getWorld().spawnParticle(org.bukkit.Particle.END_ROD, player.getLocation().add(0, 1, 0), 40, 0.4, 0.6, 0.4, 0.05);
        player.sendMessage(Component.text("Le Fragment d'Étoile s'illumine et t'offre un objet légendaire !", NamedTextColor.GOLD));
    }

    private void handleStorageBag(Player player) {
        Inventory storage = personalStorage.computeIfAbsent(player.getUniqueId(),
                uuid -> plugin.getServer().createInventory(null, 36, Component.text("Sac de Rangement")));
        player.openInventory(storage);
    }
}
