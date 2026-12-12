package ru.sinegubov.breweryluck;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class CasinoListener implements Listener {

    private final BreweryLuckAndMrDice plugin;
    private static final String MENU_TITLE = "§8§lВыбор уровня Казино";

    public CasinoListener(BreweryLuckAndMrDice plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack handItem = player.getInventory().getItemInMainHand();

        if (handItem.getType() == Material.BRICK && handItem.hasItemMeta() && handItem.getItemMeta().hasDisplayName()) {
            String name = PlainTextComponentSerializer.plainText().serialize(handItem.getItemMeta().displayName());
            if (name.equalsIgnoreCase("ViKazino")) {
                event.setCancelled(true);
                openSelectorMenu(player, 2);
                return;
            }
        }

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null) {
            Block block = event.getClickedBlock();
            if (block.getState() instanceof Sign sign) {
                String signText = getSignJoinedText(sign);

                if (signText.contains("MidKazino")) {
                    event.setCancelled(true);
                    if (StructureValidator.isValidMidKazino(block)) {
                        openSelectorMenu(player, 3);
                    } else {
                        player.sendMessage("§cСтруктура MidKazino собрана неверно! Нужен резной каменный кирпич и каменная ступенька сверху.");
                    }
                } else if (signText.contains("BigLacky")) {
                    event.setCancelled(true);
                    if (StructureValidator.isValidBigLacky(block)) {
                        openSelectorMenu(player, 5);
                    } else {
                        player.sendMessage("§cСтруктура BigLacky собрана неверно! Проверь 3 редстоун-блока, 6 железных люков, 2 лампы и кирпичную ступеньку.");
                    }
                }
            }
        }
    }

    private String getSignJoinedText(Sign sign) {
        StringBuilder sb = new StringBuilder();
        for (var line : sign.getSide(Side.FRONT).lines()) {
            sb.append(PlainTextComponentSerializer.plainText().serialize(line)).append(" ");
        }
        return sb.toString();
    }

    private void openSelectorMenu(Player player, int maxTiers) {
        Inventory inv = Bukkit.createInventory(null, 27, MENU_TITLE);

        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fMeta = filler.getItemMeta();
        fMeta.setDisplayName(" ");
        filler.setItemMeta(fMeta);
        for (int i = 0; i < 27; i++) inv.setItem(i, filler);

        CasinoTier[] tiers = CasinoTier.values();
        int[] slots = {11, 12, 13, 14, 15};

        for (int i = 0; i < maxTiers; i++) {
            CasinoTier tier = tiers[i];
            long rem = plugin.getCooldownManager().getRemainingMillis(player.getUniqueId(), tier);

            ItemStack icon = new ItemStack(tier.getIcon());
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName(tier.getTitle());

            List<String> lore = new ArrayList<>();
            lore.add("§7Шанс неудачи: §f" + tier.getNothingWeight() + "%");
            if (tier == CasinoTier.ALCOHOL) {
                lore.add("§7Цена крутки: §b32 алмаза");
            } else {
                lore.add("§7Цена крутки: §e" + tier.getCostAmount() + " шт. §7ресурсов из этого уровня");
            }
            lore.add("");
            if (rem > 0) {
                lore.add("§cПерезарядка: §f" + CooldownManager.formatTime(rem));
            } else {
                lore.add("§a► Нажми, чтобы крутить!");
            }
            meta.setLore(lore);
            icon.setItemMeta(meta);

            inv.setItem(slots[i], icon);
        }

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1.2f);
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        if (title.equals(MENU_TITLE) || title.startsWith("§8§lРулетка:") || title.startsWith("§8§lКоличество:")) {
            event.setCancelled(true);
        }

        if (!title.equals(MENU_TITLE) || !(event.getWhoClicked() instanceof Player player)) return;

        int slot = event.getRawSlot();
        CasinoTier selected = switch (slot) {
            case 11 -> CasinoTier.EASY;
            case 12 -> CasinoTier.MEDIUM;
            case 13 -> CasinoTier.HARD;
            case 14 -> CasinoTier.IMPOSSIBLE;
            case 15 -> CasinoTier.ALCOHOL;
            default -> null;
        };

        if (selected == null || event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.GRAY_STAINED_GLASS_PANE) {
            return;
        }

        long rem = plugin.getCooldownManager().getRemainingMillis(player.getUniqueId(), selected);
        if (rem > 0) {
            player.sendMessage("§cПодожди ещё §f" + CooldownManager.formatTime(rem) + " §cперед следующей круткой!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        if (!chargeCost(player, selected)) {
            if (selected == CasinoTier.ALCOHOL) {
                player.sendMessage("§cДля крутки Алкогольного казино нужно §b32 алмаза§c!");
            } else {
                player.sendMessage("§cНедостаточно ресурсов этого уровня! Нужно минимум §e" + selected.getCostAmount() + " шт.");
            }
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        plugin.getCooldownManager().setCooldown(player.getUniqueId(), selected);
        new RouletteSession(plugin, player, selected).start();
    }

    private boolean chargeCost(Player player, CasinoTier tier) {
        if (tier == CasinoTier.ALCOHOL) {
            if (!player.getInventory().containsAtLeast(new ItemStack(Material.DIAMOND), 32)) return false;
            player.getInventory().removeItem(new ItemStack(Material.DIAMOND, 32));
            return true;
        }

        Set<Material> allowed = new HashSet<>();
        for (var r : tier.getRewards()) allowed.add(r.material());

        int needed = tier.getCostAmount();
        int available = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && allowed.contains(item.getType())) {
                available += item.getAmount();
            }
        }
        if (available < needed) return false;

        int toRemove = needed;
        for (int i = 0; i < player.getInventory().getSize() && toRemove > 0; i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item != null && allowed.contains(item.getType())) {
                int take = Math.min(item.getAmount(), toRemove);
                item.setAmount(item.getAmount() - take);
                toRemove -= take;
            }
        }
        return true;
    }
}
