package ru.sinegubov.breweryluck;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class MrDiceCommand implements CommandExecutor, TabCompleter {

    private final BreweryLuckAndMrDice plugin;

    public MrDiceCommand(BreweryLuckAndMrDice plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mrdice.admin")) {
            sender.sendMessage("§cУ тебя нет прав на эту команду!");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§6[MrDice] §7Использование: §e/mrdice reload §7или §e/mrdice reset <ник>");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            CasinoTier.reloadFromConfig(plugin.getConfig());
            sender.sendMessage("§6[MrDice] §aКонфигурация config.yml успешно перезагружена!");
            return true;
        }

        if (args[0].equalsIgnoreCase("reset")) {
            if (args.length < 2) {
                sender.sendMessage("§cУкажи ник игрока: /mrdice reset <ник>");
                return true;
            }
            Player online = Bukkit.getPlayerExact(args[1]);
            OfflinePlayer target = (online != null) ? online : Bukkit.getOfflinePlayer(args[1]);
            plugin.getCooldownManager().resetAll(target.getUniqueId());
            sender.sendMessage("§6[MrDice] §aВсе кулдауны игрока §e" + args[1] + " §aсброшены!");
            if (online != null) {
                online.sendMessage("§6[MrDice] §aАдминистратор сбросил твои кулдауны в казино!");
            }
            return true;
        }

        sender.sendMessage("§cНеизвестная подкоманда. Используй reload или reset.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("mrdice.admin")) return List.of();
        if (args.length == 1) {
            return List.of("reload", "reset");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("reset")) {
            List<String> names = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) names.add(p.getName());
            return names;
        }
        return List.of();
    }
}
