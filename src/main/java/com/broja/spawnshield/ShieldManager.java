package com.broja.spawnshield;

import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ShieldManager {
    private final JavaPlugin plugin;
    private final Set<UUID> shielded = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Map<UUID, BukkitTask> tasks = new ConcurrentHashMap<>();

    public ShieldManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void giveShield(Player p) {
        final UUID id = p.getUniqueId();
        if (shielded.contains(id)) return;
        shielded.add(id);
        final boolean particles = plugin.getConfig().getBoolean("particle", true);
        final int interval = plugin.getConfig().getInt("particle-interval-ticks", 5);
        if (particles) {
            Particle particleTemp;
            try {
                particleTemp = Particle.valueOf(plugin.getConfig().getString("particle-type", "SPELL"));
            } catch (IllegalArgumentException ex) {
                particleTemp = Particle.SPELL_WITCH;
            }
            final Particle particle = particleTemp;
            BukkitTask task = new BukkitRunnable() {
                @Override
                public void run() {
                    Player pl = Bukkit.getPlayer(id);
                    if (pl == null || !shielded.contains(id)) {
                        cancel();
                        return;
                    }
                    pl.getWorld().spawnParticle(particle, pl.getLocation().add(0, 1.0, 0), 10, 0.3, 0.5, 0.3, 0.01);
                }
            }.runTaskTimer(plugin, 0L, Math.max(1, interval));
            tasks.put(id, task);
        }
        final int duration = Math.max(1, plugin.getConfig().getInt("duration", 5));
        new BukkitRunnable() {
            @Override
            public void run() {
                removeShield(id);
            }
        }.runTaskLater(plugin, duration * 20L);
        Player pl = Bukkit.getPlayer(id);
        if (pl != null && pl.isOnline()) pl.sendMessage("§aYou are protected for " + duration + " seconds.");
    }

    public void removeShield(UUID id) {
        if (!shielded.remove(id)) return;
        BukkitTask t = tasks.remove(id);
        if (t != null) t.cancel();
        Player p = Bukkit.getPlayer(id);
        if (p != null && p.isOnline()) p.sendMessage("§cYour spawn shield has ended.");
    }

    public void removeShield(Player p) {
        removeShield(p.getUniqueId());
    }

    public boolean hasShield(UUID id) {
        return shielded.contains(id);
    }

    public void shutdown() {
        for (BukkitTask t : tasks.values()) t.cancel();
        tasks.clear();
        shielded.clear();
    }
}