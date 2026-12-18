package com.example.trollmenu;

import org.bukkit.plugin.java.JavaPlugin;

public final class TrollPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        getCommand("troll").setExecutor(new TrollCommand());
        getServer().getPluginManager().registerEvents(new MenuListener(), this);
        getLogger().info("TrollMenu enabled with " + Pranks.ALL.size() + " pranks.");
    }
}
