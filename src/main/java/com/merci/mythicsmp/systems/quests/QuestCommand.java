package com.merci.mythicsmp.systems.quests;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /mythicquetes — ouvre la GUI des quêtes journalières. */
public class QuestCommand implements CommandExecutor {

    private final QuestGUI gui;

    public QuestCommand(QuestGUI gui) {
        this.gui = gui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Cette commande est réservée aux joueurs.", NamedTextColor.RED));
            return true;
        }
        player.openInventory(gui.create(player));
        return true;
    }
}
