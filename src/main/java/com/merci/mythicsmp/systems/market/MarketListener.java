package com.merci.mythicsmp.systems.market;

import com.merci.mythicsmp.economy.EconomyManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

import java.util.UUID;

/** Gère les clics dans la GUI du marché : navigation, achat, fermeture. */
public class MarketListener implements Listener {

    private final MarketManager market;
    private final MarketGUI gui;
    private final EconomyManager economy;

    public MarketListener(MarketManager market, MarketGUI gui, EconomyManager economy) {
        this.market = market;
        this.gui = gui;
        this.economy = economy;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MarketHolder holder)) return;
        event.setCancelled(true);

        boolean clickedTop = event.getClickedInventory() != null && event.getClickedInventory().equals(event.getInventory());
        if (!clickedTop) return;

        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        if (slot == MarketGUI.CLOSE_SLOT) {
            player.closeInventory();
            return;
        }
        if (slot == MarketGUI.PREV_SLOT && holder.getPage() > 0) {
            player.openInventory(gui.create(holder.getPage() - 1));
            return;
        }
        if (slot == MarketGUI.NEXT_SLOT) {
            player.openInventory(gui.create(holder.getPage() + 1));
            return;
        }

        UUID listingId = holder.getListingAt(slot);
        if (listingId == null) return;

        MarketListing listing = market.get(listingId);
        if (listing == null) {
            player.sendMessage(Component.text("Cette annonce n'est plus disponible.", NamedTextColor.RED));
            player.openInventory(gui.create(holder.getPage()));
            return;
        }
        if (listing.getSeller().equals(player.getUniqueId())) {
            player.sendMessage(Component.text("Tu ne peux pas acheter ta propre annonce. Utilise /marcheretirer.", NamedTextColor.RED));
            return;
        }
        if (!economy.has(player.getUniqueId(), listing.getPrice())) {
            player.sendMessage(Component.text("Tu n'as pas assez d'Or Brillant.", NamedTextColor.RED));
            return;
        }

        var leftover = player.getInventory().addItem(listing.getItem().clone());
        leftover.values().forEach(item -> player.getWorld().dropItem(player.getLocation(), item));

        economy.withdraw(player.getUniqueId(), listing.getPrice());
        economy.deposit(listing.getSeller(), listing.getPrice());
        market.remove(listing.getId());

        player.sendMessage(Component.text("Achat réussi !", NamedTextColor.GREEN));
        Player seller = player.getServer().getPlayer(listing.getSeller());
        if (seller != null) {
            seller.sendMessage(Component.text(player.getName() + " a acheté ton annonce pour "
                    + EconomyManager.format(listing.getPrice()) + ".", NamedTextColor.GREEN));
        }

        player.openInventory(gui.create(holder.getPage()));
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof MarketHolder) {
            event.setCancelled(true);
        }
    }
}
