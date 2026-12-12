package ru.sinegubov.breweryluck;

import org.bukkit.Material;
import java.util.List;

public enum CasinoTier {

    EASY(
            "§a§lЛёгкое казино",
            Material.COAL,
            2 * 3600_000L, // 2 часа
            1,             // 1 ресурс из пула
            30,            // 30% ничего
            List.of(
                    new RewardEntry(Material.COAL, 15, 1, 10),
                    new RewardEntry(Material.IRON_INGOT, 10, 1, 10),
                    new RewardEntry(Material.STICK, 15, 1, 10),
                    new RewardEntry(Material.STRING, 15, 1, 10),
                    new RewardEntry(Material.BONE, 15, 1, 10)
            )
    ),
    MEDIUM(
            "§e§lСреднее казино",
            Material.GOLD_INGOT,
            2 * 3600_000L, // 2 часа
            1,             // 1 ресурс из пула
            30,            // 30% ничего
            List.of(
                    new RewardEntry(Material.GOLD_INGOT, 10, 1, 10),
                    new RewardEntry(Material.LAPIS_LAZULI, 15, 1, 10),
                    new RewardEntry(Material.QUARTZ, 15, 1, 10),
                    new RewardEntry(Material.GUNPOWDER, 15, 1, 10),
                    new RewardEntry(Material.REDSTONE, 15, 1, 10)
            )
    ),
    HARD(
            "§c§lТяжёлое казино",
            Material.DIAMOND,
            3 * 3600_000L, // 3 часа
            2,             // 2 ресурса из пула
            65,            // 65% ничего
            List.of(
                    new RewardEntry(Material.DIAMOND, 10, 1, 4),
                    new RewardEntry(Material.EMERALD, 10, 1, 4),
                    new RewardEntry(Material.GHAST_TEAR, 10, 1, 4),
                    new RewardEntry(Material.NETHERITE_SCRAP, 5, 1, 2)
            )
    ),
    IMPOSSIBLE(
            "§4§lНевозможное казино",
            Material.NETHERITE_INGOT,
            4 * 3600_000L, // 4 часа
            2,             // 2 ресурса из пула
            70,            // 70% ничего
            List.of(
                    new RewardEntry(Material.DRAGON_BREATH, 5, 1, 3),
                    new RewardEntry(Material.NETHERITE_INGOT, 5, 1, 3),
                    new RewardEntry(Material.DIAMOND, 10, 1, 7),
                    new RewardEntry(Material.EMERALD, 10, 1, 7)
            )
    ),
    ALCOHOL(
            "§6§lАлкогольное казино",
            Material.BREWING_STAND,
            1 * 3600_000L, // 1 час
            32,            // 32 алмаза
            20,            // 20% ничего
            List.of()
    );

    public record RewardEntry(Material material, int weight, int minAmount, int maxAmount) {}

    private final String title;
    private final Material icon;
    private final long cooldownMillis;
    private final int costAmount;
    private final int nothingWeight;
    private final List<RewardEntry> rewards;

    CasinoTier(String title, Material icon, long cooldownMillis, int costAmount, int nothingWeight, List<RewardEntry> rewards) {
        this.title = title;
        this.icon = icon;
        this.cooldownMillis = cooldownMillis;
        this.costAmount = costAmount;
        this.nothingWeight = nothingWeight;
        this.rewards = rewards;
    }

    public String getTitle() { return title; }
    public Material getIcon() { return icon; }
    public long getCooldownMillis() { return cooldownMillis; }
    public int getCostAmount() { return costAmount; }
    public int getNothingWeight() { return nothingWeight; }
    public List<RewardEntry> getRewards() { return rewards; }
}
