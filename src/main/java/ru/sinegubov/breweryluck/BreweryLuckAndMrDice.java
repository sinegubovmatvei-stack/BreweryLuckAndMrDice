package ru.sinegubov.breweryluck;

import org.bukkit.plugin.java.JavaPlugin;

public class BreweryLuckAndMrDice extends JavaPlugin {

    private BreweryHook breweryHook;
    private CooldownManager cooldownManager;

    @Override
    public void onEnable() {
        this.breweryHook = new BreweryHook(this);
        this.cooldownManager = new CooldownManager(this);

        getServer().getPluginManager().registerEvents(new CasinoListener(this), this);
        getLogger().info("BreweryLuckAndMrDice успешно запущен!");
    }

    @Override
    public void onDisable() {
        if (cooldownManager != null) {
            cooldownManager.save();
        }
    }

    public BreweryHook getBreweryHook() {
        return breweryHook;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }
}
