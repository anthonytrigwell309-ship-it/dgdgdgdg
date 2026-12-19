package com.vexomsmp.vexomextras.mediakit;

import com.vexomsmp.vexomextras.VexomExtrasPlugin;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class DataManager {

    private final VexomExtrasPlugin plugin;
    private final File file;
    private FileConfiguration config;

    private final List<ItemStack> kitContents = new ArrayList<>();
    private final Map<UUID, Long> cooldownExpiry = new HashMap<>();

    public DataManager(VexomExtrasPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not create data.yml", e);
            }
        }
        config = YamlConfiguration.loadConfiguration(file);

        kitContents.clear();
        List<?> rawItems = config.getList("kit-contents");
        if (rawItems != null) {
            for (Object o : rawItems) {
                if (o instanceof ItemStack) {
                    kitContents.add((ItemStack) o);
                }
            }
        }

        cooldownExpiry.clear();
        if (config.isConfigurationSection("cooldowns")) {
            for (String key : config.getConfigurationSection("cooldowns").getKeys(false)) {
                try {
                    cooldownExpiry.put(UUID.fromString(key), config.getLong("cooldowns." + key));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        config.set("kit-contents", kitContents);

        config.set("cooldowns", null);
        for (Map.Entry<UUID, Long> entry : cooldownExpiry.entrySet()) {
            config.set("cooldowns." + entry.getKey(), entry.getValue());
        }

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save data.yml", e);
        }
    }

    public List<ItemStack> getKitContents() {
        return kitContents;
    }

    public void setKitContents(List<ItemStack> items) {
        kitContents.clear();
        for (ItemStack item : items) {
            if (item != null && item.getType() != Material.AIR) {
                kitContents.add(item.clone());
            }
        }
        save();
    }

    public long getCooldownExpiry(UUID uuid) {
        return cooldownExpiry.getOrDefault(uuid, 0L);
    }

    public void setCooldownExpiry(UUID uuid, long expiryEpochMillis) {
        cooldownExpiry.put(uuid, expiryEpochMillis);
        save();
    }
}
