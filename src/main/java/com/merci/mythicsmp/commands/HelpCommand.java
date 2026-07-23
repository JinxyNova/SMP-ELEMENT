package com.merci.mythicsmp.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

/**
 * Sert aussi de vérification rapide de version : si cette commande liste
 * moins d'entrées que ce qui suit, le serveur tourne un .jar plus ancien
 * que le code source actuel.
 */
public class HelpCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(Component.text("=== Commandes MythicSMP ===", NamedTextColor.GOLD));
        sender.sendMessage(line("/mythicgive <joueur> <id> [quantité]", "donner un objet mythique (OP)"));
        sender.sendMessage(line("/mythiclist", "lister tous les ids d'objets"));
        sender.sendMessage(line("/mythicboss", "invoquer Le Gardien Écarlate (OP)"));
        sender.sendMessage(line("/mythicsell <prix>", "mettre en vente l'objet en main"));
        sender.sendMessage(line("/mythicauction", "ouvrir le Marché Mythique"));
        sender.sendMessage(line("/mythicbalance", "voir ton solde"));
        sender.sendMessage(line("/mythicquests", "ouvrir quêtes + histoire"));
        return true;
    }

    private Component line(String command, String description) {
        return Component.text(command, NamedTextColor.YELLOW)
                .append(Component.text(" — " + description, NamedTextColor.GRAY));
    }
}
