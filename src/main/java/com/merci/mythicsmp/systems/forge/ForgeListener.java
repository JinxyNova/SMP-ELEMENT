package com.merci.mythicsmp.systems.forge;

import com.merci.mythicsmp.items.ItemRegistry;
import com.merci.mythicsmp.items.MythicItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * Gère les clics dans la GUI de la Forge :
 *  - seul le slot d'entrée peut recevoir/rendre un objet
 *  - un clic sur le bouton central lance une tentative d'amélioration
 *  - à la fermeture, l'objet posé est rendu au joueur (jamais perdu dans le vide)
 */
public class ForgeListener implements Listener {

    private final Plugin plugin;
    private final ForgeManager forge;
    private final ForgeGUI gui;
    private final ItemRegistry registry;

    public ForgeListener(Plugin plugin, ForgeManager forge, ForgeGUI gui, ItemRegistry registry) {
        this.plugin = plugin;
        this.forge = forge;
        this.gui = gui;
        this.registry = registry;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ForgeHolder holder)) return;
        Player player = (Player) event.getWhoClicked();

        boolean clickedTop = event.getClickedInventory() != null && event.getClickedInventory().equals(event.getInventory());

        if (clickedTop && event.getSlot() == ForgeHolder.CONFIRM_SLOT) {
            event.setCancelled(true);
            handleForgeAttempt(player, holder);
            return;
        }

        if (clickedTop && event.getSlot() != ForgeHolder.INPUT_SLOT) {
            event.setCancelled(true);
            return;
        }

        if (clickedTop && event.getSlot() == ForgeHolder.INPUT_SLOT) {
            // Autorisé : poser/reprendre un objet. On rafraîchit le bouton juste après.
            if (event.getClick() == ClickType.DOUBLE_CLICK) {
                event.setCancelled(true);
                return;
            }
            plugin.getServer().getScheduler().runTask(plugin, () -> refreshButton(holder));
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof ForgeHolder)) return;
        for (int slot : event.getRawSlots()) {
            if (slot < event.getInventory().getSize() && slot != ForgeHolder.INPUT_SLOT) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof ForgeHolder)) return;
        ItemStack input = event.getInventory().getItem(ForgeHolder.INPUT_SLOT);
        if (input != null && input.getType() != org.bukkit.Material.AIR) {
            var leftover = event.getPlayer().getInventory().addItem(input);
            leftover.values().forEach(item -> event.getPlayer().getWorld().dropItem(event.getPlayer().getLocation(), item));
        }
    }

    private void refreshButton(ForgeHolder holder) {
        ItemStack input = holder.getInventory().getItem(ForgeHolder.INPUT_SLOT);
        holder.getInventory().setItem(ForgeHolder.CONFIRM_SLOT, gui.infoButton(input));
    }

    private void handleForgeAttempt(Player player, ForgeHolder holder) {
        ItemStack input = holder.getInventory().getItem(ForgeHolder.INPUT_SLOT);
        String id = input == null ? null : com.merci.mythicsmp.utils.ItemIdentifier.getId(plugin, input);
        MythicItem definition = id == null ? null : registry.get(id);

        if (definition == null) {
            player.sendMessage(Component.text("Pose d'abord un objet mythique améliorable.", NamedTextColor.RED));
            return;
        }

        ForgeManager.Result result = forge.attemptUpgrade(player, input, definition);
        switch (result) {
            case SUCCESS -> {
                player.sendMessage(Component.text("✓ Amélioration réussie !", NamedTextColor.GREEN));
                player.playSound(net.kyori.adventure.sound.Sound.sound(
                        org.bukkit.Sound.BLOCK_ANVIL_USE, net.kyori.adventure.sound.Sound.Source.PLAYER, 1f, 1.4f));
            }
            case FAILURE -> {
                player.sendMessage(Component.text("✗ Échec... les matériaux sont perdus.", NamedTextColor.RED));
                player.playSound(net.kyori.adventure.sound.Sound.sound(
                        org.bukkit.Sound.BLOCK_ANVIL_BREAK, net.kyori.adventure.sound.Sound.Source.PLAYER, 1f, 0.8f));
            }
            case MAX_LEVEL -> player.sendMessage(Component.text("Cet objet est déjà au palier maximum.", NamedTextColor.GOLD));
            case MISSING_MATERIALS -> player.sendMessage(Component.text("Il te manque les matériaux nécessaires.", NamedTextColor.RED));
            case MISSING_COINS -> player.sendMessage(Component.text("Il te manque de l'Or Brillant.", NamedTextColor.RED));
            case MISSING_ITEM -> player.sendMessage(Component.text("Objet invalide.", NamedTextColor.RED));
        }
        refreshButton(holder);
    }
}
