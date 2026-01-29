package com.broja.spawnshield;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpawnShieldCommand implements CommandExecutor {
    private final SpawnShield plugin;

    public SpawnShieldCommand(SpawnShield plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0) {
            String sub = args[0].toLowerCase();
            if (sub.equals("reload")) {
                if (!sender.hasPermission("spawnshield.reload")) {
                    sender.sendMessage("§cNo permission.");
                    return true;
                }
                plugin.reloadConfig();
                sender.sendMessage("§aSpawnShield config reloaded.");
                return true;
            } else if (sub.equals("status")) {
                if (sender instanceof Player) {
                    Player p = (Player) sender;
                    boolean active = plugin.getShieldManager().hasShield(p.getUniqueId());
                    sender.sendMessage("§eShield active: " + active);
                } else {
                    sender.sendMessage("§eUse /spawnshield status in-game.");
                }
                return true;
            }
        }
        sender.sendMessage("§eUsage: /spawnshield reload|status");
        return true;
    }
}