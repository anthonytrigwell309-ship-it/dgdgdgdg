package com.vexomsmp.vexomextras.mediakit;

import com.vexomsmp.vexomextras.VexomExtrasPlugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MediaKitKeyCommand implements CommandExecutor {

    private final VexomExtrasPlugin plugin;

    public MediaKitKeyCommand(VexomExtrasPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /mediakitkey <give|setcontents|reload>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give":
                return handleGive(sender, args);
            case "setcontents":
                return handleSetContents(sender);
            case "reload":
                plugin.reloadConfig();
                sender.sendMessage(ChatColor.GREEN + "MediaKitKey config reloaded.");
                return true;
            default:
                sender.sendMessage(ChatColor.RED + "Unknown subcommand. Usage: /mediakitkey <give|setcontents|reload>");
                return true;
        }
    }

    // /mediakitkey give <player> [amount]
    // Gives raw key item(s). Give one to yourself, then place it into a
    // VexomCrates crate's reward pool via /crateedit so it can drop as loot,
    // or hand it straight to a player.
    private boolean handleGive(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /mediakitkey give <player> [amount]");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "That player is not online.");
            return true;
        }

        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Math.max(1, Integer.parseInt(args[2]));
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Amount must be a number.");
                return true;
            }
        }

        ItemStack key = KeyItem.build(plugin);
        key.setAmount(amount);
        target.getInventory().addItem(key);

        sender.sendMessage(ChatColor.GREEN + "Gave " + amount + " Media Kit Key(s) to " + target.getName() + ".");
        target.sendMessage(ChatColor.GREEN + "You received a Media Kit Key! Right-click it to claim your kit.");
        return true;
    }

    // /mediakitkey setcontents
    // Run this while holding the exact items you want the key to give out.
    private boolean handleSetContents(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this (stand with the kit items in your inventory).");
            return true;
        }

        Player player = (Player) sender;
        List<ItemStack> contents = new ArrayList<>();
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                contents.add(item.clone());
            }
        }

        if (contents.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Your inventory is empty - nothing to save.");
            return true;
        }

        plugin.getDataManager().setKitContents(contents);
        sender.sendMessage(ChatColor.GREEN + "Saved " + contents.size() + " item stack(s) as the Media Kit contents.");
        return true;
    }
}
