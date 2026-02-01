package com.mattwithabat.quickdeposit;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class QuickDeposit extends JavaPlugin {

    private static QuickDeposit instance;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(new DepositListener(this), this);
        getCommand("quickdeposit").setExecutor(new ToggleCommand(this));
        getLogger().info("QuickDeposit enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info("QuickDeposit disabled");
    }

    public static QuickDeposit getInstance() {
        return instance;
    }
}
