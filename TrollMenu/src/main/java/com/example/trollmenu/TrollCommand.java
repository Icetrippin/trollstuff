package com.example.trollmenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class TrollCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player admin)) {
            sender.sendMessage("Players only.");
            return true;
        }
        if (!admin.hasPermission("troll.use")) {
            admin.sendMessage(Component.text("No permission.", NamedTextColor.RED));
            return true;
        }
        if (args.length >= 1) {
            Player target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                admin.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
                return true;
            }
            Menus.openActions(admin, target);
        } else {
            Menus.openPicker(admin);
        }
        return true;
    }
}
