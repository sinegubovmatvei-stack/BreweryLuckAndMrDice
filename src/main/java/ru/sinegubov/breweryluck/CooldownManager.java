package ru.sinegubov.breweryluck;

import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class CooldownManager {

    private final BreweryLuckAndMrDice plugin;
    private final File file;
    private final YamlConfiguration config;

    public CooldownManager(BreweryLuckAndMrDice plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "cooldowns.yml");
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
        }
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public long getRemainingMillis(UUID uuid, CasinoTier tier) {
        String path = uuid + "." + tier.name();
        long unlockTime = config.getLong(path, 0L);
        return Math.max(0L, unlockTime - System.currentTimeMillis());
    }

    public void setCooldown(UUID uuid, CasinoTier tier) {
        String path = uuid + "." + tier.name();
        config.set(path, System.currentTimeMillis() + tier.getCooldownMillis());
        save();
    }

    public void resetAll(UUID uuid) {
        config.set(uuid.toString(), null);
        save();
    }

    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Ошибка сохранения cooldowns.yml: " + e.getMessage());
        }
    }

    public static String formatTime(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02dч %02dм %02dс", hours, minutes, seconds);
    }
}
