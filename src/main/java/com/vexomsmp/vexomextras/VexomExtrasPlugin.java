package com.vexomsmp.vexomextras;

import com.vexomsmp.vexomextras.elytra.ElytraListener;
import com.vexomsmp.vexomextras.mediakit.DataManager;
import com.vexomsmp.vexomextras.mediakit.KeyInteractListener;
import com.vexomsmp.vexomextras.mediakit.MediaKitKeyCommand;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class VexomExtrasPlugin extends JavaPlugin {

    private DataManager dataManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        // --- Media Kit Key ---
        dataManager = new DataManager(this);
        dataManager.load();
        getServer().getPluginManager().registerEvents(new KeyInteractListener(this), this);
        getCommand("mediakitkey").setExecutor(new MediaKitKeyCommand(this));

        // --- No Elytra Zone (needs WorldGuard) ---
        if (getServer().getPluginManager().getPlugin("WorldGuard") != null) {
            getServer().getPluginManager().registerEvents(new ElytraListener(this), this);
            getLogger().info("NoElytraZone module enabled - region: "
                    + getConfig().getString("no-elytra-zone.region-name", "spawn"));
        } else {
            getLogger().warning("WorldGuard not found - NoElytraZone module disabled (MediaKitKey still works).");
        }

        getLogger().info("VexomExtras enabled.");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.save();
        }
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    // /noelytrazone reload  and  /vexomextras reload
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage("VexomExtras config reloaded.");
            return true;
        }
        sender.sendMessage("Usage: /" + label + " reload");
        return true;
    }
}
