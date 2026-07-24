package com.merci.mythicsmp.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /mythicitem <id> [joueur] — admin uniquement, donne un objet mythique par son id. */
public class ItemGiveCommand implements CommandExecutor {

    private final ItemRegistry registry;

    public ItemGiveCommand(ItemRegistry registry) {
        this.registry = registry;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mythicsmp.item.admin")) {
            sender.sendMessage(Component.text("Tu n'as pas la permission.", NamedTextColor.RED));
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage(Component.text("Usage: /mythicitem <id> [joueur]", NamedTextColor.RED));
            return true;
        }

        MythicItem item = registry.get(args[0]);
        if (item == null) {
            sender.sendMessage(Component.text("Objet inconnu : " + args[0], NamedTextColor.RED));
            return true;
        }

        Player target;
        if (args.length >= 2) {
            target = sender.getServer().getPlayerExact(args[1]);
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

        var leftover = target.getInventory().addItem(item.createItemStack());
        leftover.values().forEach(stack -> target.getWorld().dropItem(target.getLocation(), stack));
        sender.sendMessage(Component.text("Objet donné : " + item.getName(), NamedTextColor.GREEN));
        return true;
    }
}
