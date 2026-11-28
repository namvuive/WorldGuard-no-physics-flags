package com.namvuive.wgnophysicsflags;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.association.RegionAssociable;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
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

    @SuppressWarnings("unchecked")
    static void registerPaperHooks(Plugin plugin) {
        Class<? extends Event> eventClass;
        Method getBlock;
        try {
            eventClass = (Class<? extends Event>) Class.forName("com.destroystokyo.paper.event.block.BlockDestroyEvent");
            getBlock = eventClass.getMethod("getBlock");
        } catch (ClassNotFoundException | NoSuchMethodException | ClassCastException ignored) {
            return;
        }

        plugin.getServer().getPluginManager().registerEvent(eventClass, new Listener() { }, EventPriority.NORMAL,
                (listener, event) -> handleBlockDestroy(event, getBlock), plugin);
    }

    private static void handleBlockDestroy(Event event, Method getBlock) {
        if (!(event instanceof Cancellable cancellable)) {
            return;
        }

        Block block;
        try {
            block = (Block) getBlock.invoke(event);
        } catch (ReflectiveOperationException e) {
            return;
        }
        if (block == null) {
            return;
        }

        StateFlag flag = FLAGS.get(block.getType());
        if (flag == null) {
            return;
        }

        if (!isAllowed(block.getLocation(), flag)) {
            cancellable.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPhysics(BlockPhysicsEvent event) {
        StateFlag flag = FLAGS.get(event.getBlock().getType());
        if (flag == null) {
            return;
        }

        if (!isAllowed(event.getBlock().getLocation(), flag)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFallingBlockSpawn(EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof FallingBlock falling)) {
            return;
        }

        BlockData data = falling.getBlockData();
        StateFlag flag = FLAGS.get(data.getMaterial());
        if (flag == null) {
            return;
        }

        Location location = event.getLocation();
        if (isAllowed(location, flag)) {
            return;
        }

        event.setCancelled(true);

        Block block = location.getBlock();
        if (block.getType().isAir()) {
            block.setBlockData(data, false);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFallingBlockLand(EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof FallingBlock falling)) {
            return;
        }

        StateFlag flag = FLAGS.get(falling.getBlockData().getMaterial());
        if (flag == null) {
            return;
        }

        if (!isAllowed(event.getBlock().getLocation(), flag)) {
            event.setCancelled(true);
        }
    }

    private static boolean isAllowed(Location location, StateFlag flag) {
        return query.testState(BukkitAdapter.adapt(location), (RegionAssociable) null, flag);
    }
}
