package com.vexomsmp.vexomextras.mediakit;

import com.vexomsmp.vexomextras.VexomExtrasPlugin;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Builds the physical "Media Kit Key" item and recognizes it later via a
 * persistent data tag, so it works no matter how the player obtained it
 * (admin /mediakitkey give, or dropped as loot from a VexomCrates crate
 * that an admin placed a copy of this key into).
 */
public class KeyItem {

    private static final String TAG = "mediakitkey";

    public static ItemStack build(VexomExtrasPlugin plugin) {
        Material material = Material.matchMaterial(plugin.getConfig().getString("media-kit-key.key.material", "TRIPWIRE_HOOK"));
        if (material == null) {
            material = Material.TRIPWIRE_HOOK;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        String name = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("media-kit-key.key.name", "&d&lMedia Kit Key"));
        meta.setDisplayName(name);

        List<String> lore = plugin.getConfig().getStringList("media-kit-key.key.lore").stream()
                .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                .collect(Collectors.toList());
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, TAG), PersistentDataType.BYTE, (byte) 1);

        item.setItemMeta(meta);
        return item;
    }

    public static boolean isKey(VexomExtrasPlugin plugin, ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(new NamespacedKey(plugin, TAG), PersistentDataType.BYTE);
    }
}
