package ru.sinegubov.breweryluck;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class RouletteSession {

    private final BreweryLuckAndMrDice plugin;
    private final Player player;
    private final CasinoTier tier;

    public RouletteSession(BreweryLuckAndMrDice plugin, Player player, CasinoTier tier) {
        this.plugin = plugin;
        this.player = player;
        this.tier = tier;
    }

    public void start() {
        CasinoTier.RewardEntry wonReward = rollReward();
        boolean isAlcoholWin = (tier == CasinoTier.ALCOHOL && wonReward != null);

        List<ItemStack> tape = new ArrayList<>();
        for (int i = 0; i < 35; i++) {
            tape.add(createRandomVisualItem());
        }

        ItemStack winningVisual;
        if (wonReward == null) {
            winningVisual = createNothingItem();
        } else if (isAlcoholWin) {
            winningVisual = plugin.getBreweryHook().getRandomBreweryDrink(1);
        } else {
            winningVisual = new ItemStack(wonReward.material());
        }
        tape.set(28, winningVisual);

        Inventory gui = Bukkit.createInventory(null, 27, "§8§lРулетка: " + tier.getTitle());
        setupHorizontalFrame(gui);
        player.openInventory(gui);

        new BukkitRunnable() {
            int step = 0;
            int tickCounter = 0;
            final int totalSteps = 24;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }

                int delay = (step < 15) ? 2 : (step < 21 ? 4 : 7);
                tickCounter++;
                if (tickCounter < delay) return;
                tickCounter = 0;

                for (int i = 0; i < 9; i++) {
                    gui.setItem(9 + i, tape.get(step + i));
                }
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.4f);

                step++;
                if (step > totalSteps) {
                    cancel();
                    onHorizontalFinish(wonReward, winningVisual);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void onHorizontalFinish(CasinoTier.RewardEntry wonReward, ItemStack winningVisual) {
        if (wonReward == null) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 0.8f);
            player.sendMessage("§7[Казино] §cУвы, выпало «Ничего»! Повезёт в следующий раз.");
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) player.closeInventory();
            }, 30L);
            return;
        }

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.5f);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                startVerticalSlotMachine(wonReward, winningVisual);
            }
        }, 20L);
    }

    private void startVerticalSlotMachine(CasinoTier.RewardEntry reward, ItemStack basePrize) {
        int min = reward.minAmount();
        int max = reward.maxAmount();

        int n1 = ThreadLocalRandom.current().nextInt(min, max + 1);
        int n2 = ThreadLocalRandom.current().nextInt(min, max + 1);
        int n3 = ThreadLocalRandom.current().nextInt(min, max + 1);
        int finalAmount = (int) Math.round((n1 + n2 + n3) / 3.0);

        Inventory slotGui = Bukkit.createInventory(null, 27, "§8§lКоличество: " + tier.getTitle());
        ItemStack bg = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta bgMeta = bg.getItemMeta();
        bgMeta.setDisplayName(" ");
        bg.setItemMeta(bgMeta);
        for (int i = 0; i < 27; i++) slotGui.setItem(i, bg);

        ItemStack pointer = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
        ItemMeta pMeta = pointer.getItemMeta();
        pMeta.setDisplayName("§a► Линия выигрыша ◄");
        pointer.setItemMeta(pMeta);
        slotGui.setItem(10, pointer);
        slotGui.setItem(16, pointer);

        player.openInventory(slotGui);

        int[] col1 = {2, 11, 20};
        int[] col2 = {4, 13, 22};
        int[] col3 = {6, 15, 24};

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                ticks++;

                if (ticks < 15) {
                    updateColumn(slotGui, col1, basePrize, ThreadLocalRandom.current().nextInt(min, max + 1));
                } else if (ticks == 15) {
                    updateColumn(slotGui, col1, basePrize, n1);
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1.0f);
                }

                if (ticks < 25) {
                    updateColumn(slotGui, col2, basePrize, ThreadLocalRandom.current().nextInt(min, max + 1));
                } else if (ticks == 25) {
                    updateColumn(slotGui, col2, basePrize, n2);
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1.2f);
                }

                if (ticks < 35) {
                    updateColumn(slotGui, col3, basePrize, ThreadLocalRandom.current().nextInt(min, max + 1));
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.8f);
                } else if (ticks == 35) {
                    updateColumn(slotGui, col3, basePrize, n3);
                    player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1f, 1.2f);
                    cancel();

                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (!player.isOnline()) return;
                        player.closeInventory();
                        givePrize(basePrize, finalAmount, n1, n2, n3);
                    }, 30L);
                }
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void updateColumn(Inventory inv, int[] slots, ItemStack basePrize, int centerVal) {
        ItemStack top = basePrize.clone();
        top.setAmount(Math.max(1, centerVal - 1));

        ItemStack mid = basePrize.clone();
        mid.setAmount(centerVal);
        ItemMeta mMeta = mid.getItemMeta();
        mMeta.setDisplayName("§e§lВыпало: x" + centerVal);
        mid.setItemMeta(mMeta);

        ItemStack bot = basePrize.clone();
        bot.setAmount(centerVal + 1);

        inv.setItem(slots[0], top);
        inv.setItem(slots[1], mid);
        inv.setItem(slots[2], bot);
    }

    private void givePrize(ItemStack basePrize, int finalAmount, int n1, int n2, int n3) {
        ItemStack prize = basePrize.clone();
        prize.setAmount(finalAmount);

        Map<Integer, ItemStack> overflow = player.getInventory().addItem(prize);
        for (ItemStack drop : overflow.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }

        player.sendMessage("§6§l[Казино] §aБарабаны показали: §e[" + n1 + " | " + n2 + " | " + n3 + "] §a→ Среднее: §b" + finalAmount + " шт.!");
    }

    private CasinoTier.RewardEntry rollReward() {
        int totalWeight = tier.getNothingWeight();
        if (tier == CasinoTier.ALCOHOL) {
            totalWeight += tier.getAlcoholWeight();
        } else {
            for (var r : tier.getRewards()) totalWeight += r.weight();
        }

        int roll = ThreadLocalRandom.current().nextInt(totalWeight);
        if (roll < tier.getNothingWeight()) return null;

        if (tier == CasinoTier.ALCOHOL) {
            return new CasinoTier.RewardEntry(Material.POTION, tier.getAlcoholWeight(), tier.getAlcoholMin(), tier.getAlcoholMax());
        }

        int current = tier.getNothingWeight();
        for (var r : tier.getRewards()) {
            current += r.weight();
            if (roll < current) return r;
        }
        return null;
    }

    private ItemStack createRandomVisualItem() {
        if (ThreadLocalRandom.current().nextInt(100) < tier.getNothingWeight()) {
            return createNothingItem();
        }
        if (tier == CasinoTier.ALCOHOL) {
            return plugin.getBreweryHook().getRandomBreweryDrink(1);
        }
        var list = tier.getRewards();
        return new ItemStack(list.get(ThreadLocalRandom.current().nextInt(list.size())).material());
    }

    private ItemStack createNothingItem() {
        ItemStack barrier = new ItemStack(Material.BARRIER);
        ItemMeta meta = barrier.getItemMeta();
        meta.setDisplayName("§cНичего");
        barrier.setItemMeta(meta);
        return barrier;
    }

    private void setupHorizontalFrame(Inventory gui) {
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta gMeta = glass.getItemMeta();
        gMeta.setDisplayName(" ");
        glass.setItemMeta(gMeta);

        ItemStack marker = new ItemStack(Material.GOLD_BLOCK);
        ItemMeta mMeta = marker.getItemMeta();
        mMeta.setDisplayName("§6▼ ВЫИГРЫШНЫЙ СЛОТ ▼");
        marker.setItemMeta(mMeta);

        for (int i = 0; i < 9; i++) gui.setItem(i, glass);
        for (int i = 18; i < 27; i++) gui.setItem(i, glass);
        gui.setItem(4, marker);
        gui.setItem(22, marker);
    }
}

