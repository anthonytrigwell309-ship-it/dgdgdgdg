package com.vexomsmp.vexomextras.elytra;

import com.vexomsmp.vexomextras.VexomExtrasPlugin;

import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ElytraListener implements Listener {

    private final VexomExtrasPlugin plugin;
    private final Map<UUID, Long> lastMessage = new HashMap<>();

    public ElytraListener(VexomExtrasPlugin plugin) {
        this.plugin = plugin;
    }

    // Stops a player from starting to glide while already inside the region.
    @EventHandler
    public void onToggleGlide(EntityToggleGlideEvent event) {
        if (!event.isGliding()) {
            return; // they're stopping, not starting - nothing to block
        }

        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) {
            return;
        }
        Player player = (Player) entity;

        if (player.hasPermission("noelytrazone.bypass")) {
            return;
        }

        String region = plugin.getConfig().getString("no-elytra-zone.region-name", "spawn");
        if (RegionUtil.isInRegion(player.getLocation(), region)) {
            event.setCancelled(true);
            warn(player);
        }
    }

    // Catches a player who starts gliding outside the region and flies into it.
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (!player.isGliding()) {
            return;
        }
        if (player.hasPermission("noelytrazone.bypass")) {
            return;
        }

        // Cheap check: only bother once they've actually changed block position.
        if (event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockY() == event.getTo().getBlockY()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        String region = plugin.getConfig().getString("no-elytra-zone.region-name", "spawn");
        if (RegionUtil.isInRegion(player.getLocation(), region)) {
            player.setGliding(false);
            warn(player);
        }
    }

    private void warn(Player player) {
        long cooldownMillis = plugin.getConfig().getLong("no-elytra-zone.message-cooldown-seconds", 3) * 1000L;
        long now = System.currentTimeMillis();
        long last = lastMessage.getOrDefault(player.getUniqueId(), 0L);

        if (now - last < cooldownMillis) {
            return;
        }
        lastMessage.put(player.getUniqueId(), now);

        String message = plugin.getConfig().getString("no-elytra-zone.messages.blocked", "&cElytra is disabled here!");
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
    }
}
