package com.namvuive.wgnophysicsflags;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import org.bukkit.plugin.java.JavaPlugin;

public final class WGNoPhysicsFlagsPlugin extends JavaPlugin {

    public static final StateFlag FLAG_SAND = new StateFlag("allow-physics-sand", true);
    public static final StateFlag FLAG_GRAVEL = new StateFlag("allow-physics-gravel", true);
    public static final StateFlag FLAG_CONCRETE_POWDER = new StateFlag("allow-physics-concrete-powder", true);
    public static final StateFlag FLAG_OTHER = new StateFlag("allow-physics-other", true);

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
        NoPhysicsListener.registerPaperHooks(this);
        getServer().getPluginManager().registerEvents(new NoPhysicsListener(), this);
    }
}
