package com.namvuive.wgnophysicsflags;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import org.bukkit.plugin.java.JavaPlugin;

public final class WGNoPhysicsFlagsPlugin extends JavaPlugin {

    public static final StateFlag FLAG_SAND = new StateFlag("no-physics-sand", true);
    public static final StateFlag FLAG_GRAVEL = new StateFlag("no-physics-gravel", true);
    public static final StateFlag FLAG_CONCRETE_POWDER = new StateFlag("no-physics-concrete-powder", true);
    public static final StateFlag FLAG_OTHER = new StateFlag("no-physics-other", true);

    @Override
    public void onLoad() {
        FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();
        registry.register(FLAG_SAND);
        registry.register(FLAG_GRAVEL);
        registry.register(FLAG_CONCRETE_POWDER);
        registry.register(FLAG_OTHER);
    }

    @Override
    public void onEnable() {
        NoPhysicsListener.init();
        getServer().getPluginManager().registerEvents(new NoPhysicsListener(), this);
    }
}
