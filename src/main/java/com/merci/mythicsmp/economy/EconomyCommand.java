package com.merci.mythicsmp.economy;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /mythicsolde [joueur] — consulte un solde.
 * /mythicargent <joueur> <montant> — crédite un joueur (admin, ex: pour les rewards manuels).
 */
public class EconomyCommand implements CommandExecutor {

    private final EconomyManager economy;

    public EconomyCommand(EconomyManager economy) {
        this.economy = economy;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (label.equalsIgnoreCase("mythicsolde")) {
            return handleBalance(sender, args);
        }
        return handleGive(sender, args);
    }

    private boolean handleBalance(CommandSender sender, String[] args) {
        Player target;
        if (args.length >= 1) {
            target = sender.getServer().getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(Component.text("Joueur introuvable ou hors ligne.", NamedTextColor.RED));
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            sender.sendMessage(Component.text("Précise un joueur depuis la console.", NamedTextColor.RED));
            return true;
        }
        double balance = economy.getBalance(target.getUniqueId());
        sender.sendMessage(Component.text(target.getName() + " possède " + EconomyManager.format(balance) + ".", NamedTextColor.GOLD));
        return true;
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mythicsmp.economy.admin")) {
            sender.sendMessage(Component.text("Tu n'as pas la permission.", NamedTextColor.RED));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /mythicargent <joueur> <montant>", NamedTextColor.RED));
            return true;
        }
        Player target = sender.getServer().getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(Component.text("Joueur introuvable ou hors ligne.", NamedTextColor.RED));
            return true;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(Component.text("Montant invalide.", NamedTextColor.RED));
            return true;
        }
        economy.deposit(target.getUniqueId(), amount);
        sender.sendMessage(Component.text(target.getName() + " a reçu " + EconomyManager.format(amount) + ".", NamedTextColor.GREEN));
        target.sendMessage(Component.text("Tu as reçu " + EconomyManager.format(amount) + ".", NamedTextColor.GREEN));
        return true;
    }
}
