package com.lemon.lemonspawn;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SpawnCommand implements CommandExecutor {

    private final LemonSpawn plugin;

    public SpawnCommand(LemonSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        String cmd = command.getName().toLowerCase();

        switch (cmd) {
            case "spawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMsg("players-only"));
                    return true;
                }
                if (!player.hasPermission("lemonspawn.use") && !player.hasPermission("lemonspawn.admin")) {
                    player.sendMessage(plugin.getMsg("no-permission"));
                    return true;
                }
                plugin.startSpawnCountdown(player);
                return true;
            }
            case "setspawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMsg("players-only"));
                    return true;
                }
                if (!player.hasPermission("lemonspawn.admin")) {
                    player.sendMessage(plugin.getMsg("no-permission"));
                    return true;
                }
                plugin.setSpawnLocation(player.getLocation());
                player.sendMessage(plugin.getMsg("spawn-set"));
                return true;
            }
            case "delspawn" -> {
                if (!sender.hasPermission("lemonspawn.admin")) {
                    sender.sendMessage(plugin.getMsg("no-permission"));
                    return true;
                }
                plugin.deleteSpawnLocation();
                sender.sendMessage(plugin.getMsg("spawn-deleted"));
                return true;
            }
            case "lemonreload" -> {
                if (!sender.hasPermission("lemonspawn.admin")) {
                    sender.sendMessage(plugin.getMsg("no-permission"));
                    return true;
                }
                plugin.reloadConfig();
                sender.sendMessage(plugin.getMsg("reloaded"));
                return true;
            }
            default -> {
                return false;
            }
        }
    }
}
