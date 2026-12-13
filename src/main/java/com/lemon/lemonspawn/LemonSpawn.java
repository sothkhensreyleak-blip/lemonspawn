package com.lemon.lemonspawn;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LemonSpawn extends JavaPlugin {

    private final Map<UUID, Integer> activeTasks = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();

        SpawnCommand spawnCommand = new SpawnCommand(this);
        if (getCommand("spawn") != null) getCommand("spawn").setExecutor(spawnCommand);
        if (getCommand("setspawn") != null) getCommand("setspawn").setExecutor(spawnCommand);
        if (getCommand("delspawn") != null) getCommand("delspawn").setExecutor(spawnCommand);
        if (getCommand("lemonreload") != null) getCommand("lemonreload").setExecutor(spawnCommand);

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
    }

    @Override
    public void onDisable() {
        activeTasks.clear();
        Bukkit.getScheduler().cancelTasks(this);
    }

    public String getMsg(String path) {
        String prefix = getConfig().getString("messages.prefix", "");
        String raw = getConfig().getString("messages." + path, "");
        return SmallCaps.format(prefix + raw);
    }

    public boolean hasSpawn() {
        return getConfig().getBoolean("spawn.enabled", false)
                && getConfig().getString("spawn.world") != null
                && Bukkit.getWorld(getConfig().getString("spawn.world")) != null;
    }

    public Location getSpawnLocation() {
        if (!hasSpawn()) return null;
        FileConfiguration cfg = getConfig();
        return new Location(
                Bukkit.getWorld(cfg.getString("spawn.world")),
                cfg.getDouble("spawn.x"),
                cfg.getDouble("spawn.y"),
                cfg.getDouble("spawn.z"),
                (float) cfg.getDouble("spawn.yaw"),
                (float) cfg.getDouble("spawn.pitch")
        );
    }

    public void setSpawnLocation(Location loc) {
        FileConfiguration cfg = getConfig();
        cfg.set("spawn.enabled", true);
        cfg.set("spawn.world", loc.getWorld().getName());
        cfg.set("spawn.x", loc.getX());
        cfg.set("spawn.y", loc.getY());
        cfg.set("spawn.z", loc.getZ());
        cfg.set("spawn.yaw", loc.getYaw());
        cfg.set("spawn.pitch", loc.getPitch());
        saveConfig();
    }

    public void deleteSpawnLocation() {
        getConfig().set("spawn.enabled", false);
        saveConfig();
    }

    public void startSpawnCountdown(Player player) {
        if (!hasSpawn()) {
            player.sendMessage(getMsg("spawn-not-set"));
            return;
        }

        UUID uuid = player.getUniqueId();
        if (activeTasks.containsKey(uuid)) {
            player.sendMessage(getMsg("already-teleporting"));
            return;
        }

        int seconds = Math.max(1, getConfig().getInt("cooldown-seconds", 5));

        new BukkitRunnable() {
            int remaining = seconds;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    activeTasks.remove(uuid);
                    cancel();
                    return;
                }

                if (remaining > 0) {
                    String msg = getMsg("countdown").replace("%seconds%", String.valueOf(remaining));
                    player.sendMessage(msg);
                    playCountdownSound(player);
                    remaining--;
                } else {
                    Location spawn = getSpawnLocation();
                    if (spawn != null) {
                        player.teleport(spawn);
                        playTeleportSound(player);
                        player.sendMessage(getMsg("teleported"));
                    } else {
                        player.sendMessage(getMsg("spawn-not-set"));
                    }
                    activeTasks.remove(uuid);
                    cancel();
                }
            }
        }.runTaskTimer(this, 0L, 20L);

        activeTasks.put(uuid, 1);
    }

    private void playCountdownSound(Player player) {
        if (!getConfig().getBoolean("countdown-sound.enabled", true)) return;
        String soundName = getConfig().getString("countdown-sound.sound", "BLOCK_NOTE_BLOCK_PLING");
        float volume = (float) getConfig().getDouble("countdown-sound.volume", 1.0);
        float pitch = (float) getConfig().getDouble("countdown-sound.pitch", 1.2);
        try {
            Sound sound = Sound.valueOf(soundName.toUpperCase());
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (IllegalArgumentException ignored) {
        }
    }

    private void playTeleportSound(Player player) {
        if (!getConfig().getBoolean("teleport-sound.enabled", true)) return;
        String soundName = getConfig().getString("teleport-sound.sound", "ENTITY_ENDERMAN_TELEPORT");
        float volume = (float) getConfig().getDouble("teleport-sound.volume", 1.0);
        float pitch = (float) getConfig().getDouble("teleport-sound.pitch", 1.0);
        try {
            Sound sound = Sound.valueOf(soundName.toUpperCase());
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (IllegalArgumentException ignored) {
        }
    }
}
