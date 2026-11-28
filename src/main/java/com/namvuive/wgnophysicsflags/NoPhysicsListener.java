package com.namvuive.wgnophysicsflags;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.association.RegionAssociable;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPhysicsEvent;

import java.util.EnumMap;
import java.util.Map;

public final class NoPhysicsListener implements Listener {

    private static final Map<Material, StateFlag> FLAGS = new EnumMap<>(Material.class);
    private static RegionQuery query;

    static {
        FLAGS.put(Material.SAND, WGNoPhysicsFlagsPlugin.FLAG_SAND);
        FLAGS.put(Material.RED_SAND, WGNoPhysicsFlagsPlugin.FLAG_SAND);
        FLAGS.put(Material.GRAVEL, WGNoPhysicsFlagsPlugin.FLAG_GRAVEL);

        for (Material material : Material.values()) {
            if (material.name().endsWith("_CONCRETE_POWDER")) {
                FLAGS.put(material, WGNoPhysicsFlagsPlugin.FLAG_CONCRETE_POWDER);
            }
        }

        FLAGS.put(Material.ANVIL, WGNoPhysicsFlagsPlugin.FLAG_OTHER);
        FLAGS.put(Material.CHIPPED_ANVIL, WGNoPhysicsFlagsPlugin.FLAG_OTHER);
        FLAGS.put(Material.DAMAGED_ANVIL, WGNoPhysicsFlagsPlugin.FLAG_OTHER);
        FLAGS.put(Material.DRAGON_EGG, WGNoPhysicsFlagsPlugin.FLAG_OTHER);
        FLAGS.put(Material.POINTED_DRIPSTONE, WGNoPhysicsFlagsPlugin.FLAG_OTHER);
        FLAGS.put(Material.SCAFFOLDING, WGNoPhysicsFlagsPlugin.FLAG_OTHER);
    }

    static void init() {
        query = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPhysics(BlockPhysicsEvent event) {
        StateFlag flag = FLAGS.get(event.getBlock().getType());
        if (flag == null) {
            return;
        }

        Location location = event.getBlock().getLocation();
        if (!query.testState(BukkitAdapter.adapt(location), (RegionAssociable) null, flag)) {
            event.setCancelled(true);
        }
    }
}
