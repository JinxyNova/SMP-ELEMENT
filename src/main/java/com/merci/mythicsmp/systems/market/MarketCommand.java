package com.merci.mythicsmp.systems.market;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * /marche — ouvre la GUI du marché.
 * /marchevendre <prix> — met en vente l'objet en main.
 * /marcheretirer — retire ta première annonce active.
 */
public class MarketCommand implements CommandExecutor {

    private final MarketManager market;
    private final MarketGUI gui;

    public MarketCommand(MarketManager market, MarketGUI gui) {
        this.market = market;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Cette commande est réservée aux joueurs.", NamedTextColor.RED));
            return true;
        }

        return switch (label.toLowerCase()) {
            case "marche" -> {
                player.openInventory(gui.create(0));
                yield true;
            }
            case "marchevendre" -> handleSell(player, args);
            case "marcheretirer" -> handleWithdraw(player);
            default -> false;
        };
    }

    private boolean handleSell(Player player, String[] args) {
        if (args.length < 1) {
            player.sendMessage(Component.text("Usage: /marchevendre <prix>", NamedTextColor.RED));
            return true;
        }
        double price;
        try {
            price = Double.parseDouble(args[0]);
        } catch (NumberFormatException e) {
            player.sendMessage(Component.text("Prix invalide.", NamedTextColor.RED));
            return true;
        }
        if (price <= 0) {
            player.sendMessage(Component.text("Le prix doit être positif.", NamedTextColor.RED));
            return true;
        }

        ItemStack inHand = player.getInventory().getItemInMainHand();
        if (inHand.getType().isAir()) {
            player.sendMessage(Component.text("Tiens l'objet à vendre en main.", NamedTextColor.RED));
            return true;
        }

        market.addListing(player.getUniqueId(), player.getName(), inHand, price);
        player.getInventory().setItemInMainHand(null);
        player.sendMessage(Component.text("Annonce publiée sur le marché !", NamedTextColor.GREEN));
        return true;
    }

    private boolean handleWithdraw(Player player) {
        var mine = market.byPlayer(player.getUniqueId());
        if (mine.isEmpty()) {
            player.sendMessage(Component.text("Tu n'as aucune annonce active.", NamedTextColor.RED));
            return true;
        }
        MarketListing listing = mine.get(0);
        var leftover = player.getInventory().addItem(listing.getItem().clone());
        leftover.values().forEach(item -> player.getWorld().dropItem(player.getLocation(), item));
        market.remove(listing.getId());
        player.sendMessage(Component.text("Annonce retirée du marché.", NamedTextColor.GREEN));
        return true;
    }
}
