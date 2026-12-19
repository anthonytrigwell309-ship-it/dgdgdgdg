package com.vexomsmp.vexomextras.mediakit;

import com.vexomsmp.vexomextras.VexomExtrasPlugin;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class KeyInteractListener implements Listener {

    private final VexomExtrasPlugin plugin;

    public KeyInteractListener(VexomExtrasPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        // Avoid this firing twice (once per hand) on versions that report both.
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!KeyItem.isKey(plugin, item)) {
            return;
        }

        event.setCancelled(true);

        List<ItemStack> contents = plugin.getDataManager().getKitContents();
        List<String> commands = plugin.getConfig().getStringList("media-kit-key.commands-on-claim");

        if (contents.isEmpty() && commands.isEmpty()) {
            player.sendMessage(color(plugin.getConfig().getString("media-kit-key.messages.no-contents",
                    "&cThe media kit has no items set yet. Ask an admin to run /mediakitkey setcontents.")));
            return;
        }

        long now = System.currentTimeMillis();
        long expiry = plugin.getDataManager().getCooldownExpiry(player.getUniqueId());

        if (!player.hasPermission("mediakitkey.bypasscooldown") && now < expiry) {
            String message = color(plugin.getConfig().getString("media-kit-key.messages.cooldown",
                    "&cYou can use this key again in &f%time%&c."));
            player.sendMessage(message.replace("%time%", formatTime(expiry - now)));
            return;
        }

        for (ItemStack kitItem : contents) {
            player.getInventory().addItem(kitItem.clone());
        }

        boolean asConsole = !plugin.getConfig().getString("media-kit-key.run-commands-as", "console").equalsIgnoreCase("player");
        for (String rawCommand : commands) {
            String cmd = rawCommand.replace("%player%", player.getName());
            if (cmd.startsWith("/")) {
                cmd = cmd.substring(1);
            }
            if (asConsole) {
                plugin.getServer().dispatchCommand(plugin.getServer().getConsoleSender(), cmd);
            } else {
                player.performCommand(cmd);
            }
        }

        if (item.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(null);
        } else {
            item.setAmount(item.getAmount() - 1);
        }

        long cooldownMinutes = plugin.getConfig().getLong("media-kit-key.cooldown-minutes", 60);
        plugin.getDataManager().setCooldownExpiry(player.getUniqueId(), now + TimeUnit.MINUTES.toMillis(cooldownMinutes));

        player.sendMessage(color(plugin.getConfig().getString("media-kit-key.messages.claimed", "&aYou claimed the &dMedia Kit&a!")));
    }

    private String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    private String formatTime(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        if (minutes > 0) {
            return minutes + "m " + seconds + "s";
        }
        return seconds + "s";
    }
}
