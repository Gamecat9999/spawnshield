package com.broja.spawnshield;

import org.bukkit.plugin.java.JavaPlugin;

public class SpawnShield extends JavaPlugin {
    private ShieldManager shieldManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.shieldManager = new ShieldManager(this);
        getServer().getPluginManager().registerEvents(new ShieldListener(shieldManager), this);
        if (getCommand("spawnshield") != null) getCommand("spawnshield").setExecutor(new SpawnShieldCommand(this));
        getLogger().info("SpawnShield enabled");
    }

    @Override
    public void onDisable() {
        if (shieldManager != null) shieldManager.shutdown();
        getLogger().info("SpawnShield disabled");
    }

    public ShieldManager getShieldManager() {
        return shieldManager;
    }
}