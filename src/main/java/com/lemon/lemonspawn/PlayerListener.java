package com.lemon.lemonspawn;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerListener implements Listener {

    private final LemonSpawn plugin;

    public PlayerListener(LemonSpawn plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (!plugin.getConfig().getBoolean("auto-respawn", true)) return;
        if (!plugin.hasSpawn()) return;

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (event.getPlayer().isDead()) {
                event.getPlayer().spigot().respawn();
            }
        });
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (!plugin.getConfig().getBoolean("auto-respawn", true)) return;
        Location spawn = plugin.getSpawnLocation();
        if (spawn != null) {
            event.setRespawnLocation(spawn);
        }
    }
}
