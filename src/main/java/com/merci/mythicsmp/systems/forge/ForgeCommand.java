package com.merci.mythicsmp.systems.forge;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;

/** /mythicforge — ouvre la GUI de la Forge d'Amélioration. */
public class ForgeCommand implements CommandExecutor {

    private final Plugin plugin;
    private final ForgeGUI gui;

    public ForgeCommand(Plugin plugin, ForgeGUI gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Cette commande est réservée aux joueurs.", NamedTextColor.RED));
            return true;
        }
        ForgeHolder holder = new ForgeHolder();
        Inventory inventory = gui.create(plugin, holder);
        holder.setInventory(inventory);
        player.openInventory(inventory);
        return true;
    }
}
