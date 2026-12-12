package ru.sinegubov.breweryluck;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public enum CasinoTier {

    EASY("§a§lЛёгкое казино", Material.COAL, 120 * 60_000L, 1, 30, 80, 1, 10, List.of(
            new RewardEntry(Material.COAL, 15, 1, 10),
            new RewardEntry(Material.IRON_INGOT, 10, 1, 10),
            new RewardEntry(Material.STICK, 15, 1, 10),
            new RewardEntry(Material.STRING, 15, 1, 10),
            new RewardEntry(Material.BONE, 15, 1, 10)
    )),
    MEDIUM("§e§lСреднее казино", Material.GOLD_INGOT, 120 * 60_000L, 1, 30, 80, 1, 10, List.of(
            new RewardEntry(Material.GOLD_INGOT, 10, 1, 10),
            new RewardEntry(Material.LAPIS_LAZULI, 15, 1, 10),
            new RewardEntry(Material.QUARTZ, 15, 1, 10),
            new RewardEntry(Material.GUNPOWDER, 15, 1, 10),
            new RewardEntry(Material.REDSTONE, 15, 1, 10)
    )),
    HARD("§c§lТяжёлое казино", Material.DIAMOND, 180 * 60_000L, 2, 65, 80, 1, 4, List.of(
            new RewardEntry(Material.DIAMOND, 10, 1, 4),
            new RewardEntry(Material.EMERALD, 10, 1, 4),
            new RewardEntry(Material.GHAST_TEAR, 10, 1, 4),
            new RewardEntry(Material.NETHERITE_SCRAP, 5, 1, 2)
    )),
    IMPOSSIBLE("§4§lНевозможное казино", Material.NETHERITE_INGOT, 240 * 60_000L, 2, 70, 80, 1, 7, List.of(
            new RewardEntry(Material.DRAGON_BREATH, 5, 1, 3),
            new RewardEntry(Material.NETHERITE_INGOT, 5, 1, 3),
            new RewardEntry(Material.DIAMOND, 10, 1, 7),
            new RewardEntry(Material.EMERALD, 10, 1, 7)
    )),
    ALCOHOL("§6§lАлкогольное казино", Material.BREWING_STAND, 60 * 60_000L, 32, 20, 80, 1, 3, List.of());

    public record RewardEntry(Material material, int weight, int minAmount, int maxAmount) {}

    private String title;
    private Material icon;
    private long cooldownMillis;
    private int costAmount;
    private int nothingWeight;
    private int alcoholWeight;
    private int alcoholMin;
    private int alcoholMax;
    private List<RewardEntry> rewards;

    CasinoTier(String title, Material icon, long cooldownMillis, int costAmount, int nothingWeight,
               int alcoholWeight, int alcoholMin, int alcoholMax, List<RewardEntry> rewards) {
        this.title = title;
        this.icon = icon;
        this.cooldownMillis = cooldownMillis;
        this.costAmount = costAmount;
        this.nothingWeight = nothingWeight;
        this.alcoholWeight = alcoholWeight;
        this.alcoholMin = alcoholMin;
        this.alcoholMax = alcoholMax;
        this.rewards = rewards;
    }

    public static void reloadFromConfig(FileConfiguration config) {
        for (CasinoTier tier : values()) {
            ConfigurationSection sec = config.getConfigurationSection("tiers." + tier.name());
            if (sec == null) continue;

            tier.title = sec.getString("title", tier.title);
            Material parsedIcon = Material.matchMaterial(sec.getString("icon", tier.icon.name()));
            if (parsedIcon != null) tier.icon = parsedIcon;

            tier.cooldownMillis = sec.getLong("cooldown-minutes", tier.cooldownMillis / 60_000L) * 60_000L;
            tier.costAmount = sec.getInt("cost-amount", tier.costAmount);
            tier.nothingWeight = sec.getInt("nothing-weight", tier.nothingWeight);
            tier.alcoholWeight = sec.getInt("alcohol-weight", tier.alcoholWeight);
            tier.alcoholMin = sec.getInt("min-amount", tier.alcoholMin);
            tier.alcoholMax = sec.getInt("max-amount", tier.alcoholMax);

            if (sec.isList("rewards")) {
                List<RewardEntry> loaded = new ArrayList<>();
                for (String line : sec.getStringList("rewards")) {
                    String[] parts = line.split(":");
                    if (parts.length == 4) {
                        Material mat = Material.matchMaterial(parts[0].trim());
                        if (mat != null) {
                            loaded.add(new RewardEntry(
                                    mat,
                                    Integer.parseInt(parts[1].trim()),
                                    Integer.parseInt(parts[2].trim()),
                                    Integer.parseInt(parts[3].trim())
                            ));
                        }
                    }
                }
                if (!loaded.isEmpty()) {
                    tier.rewards = loaded;
                }
            }
        }
    }

    public String getTitle() { return title; }
    public Material getIcon() { return icon; }
    public long getCooldownMillis() { return cooldownMillis; }
    public int getCostAmount() { return costAmount; }
    public int getNothingWeight() { return nothingWeight; }
    public int getAlcoholWeight() { return alcoholWeight; }
    public int getAlcoholMin() { return alcoholMin; }
    public int getAlcoholMax() { return alcoholMax; }
    public List<RewardEntry> getRewards() { return rewards; }
}
