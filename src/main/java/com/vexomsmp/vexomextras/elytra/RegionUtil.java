package com.vexomsmp.vexomextras.elytra;


import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;

public class RegionUtil {

    public static boolean isInRegion(Location location, String regionName) {
        if (location == null || location.getWorld() == null) {
            return false;
        }

        RegionQuery query = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
        com.sk89q.worldedit.util.Location wgLocation = BukkitAdapter.adapt(location);

        for (ProtectedRegion region : query.getApplicableRegions(wgLocation)) {
            if (region.getId().equalsIgnoreCase(regionName)) {
                return true;
            }
        }
        return false;
    }
}
