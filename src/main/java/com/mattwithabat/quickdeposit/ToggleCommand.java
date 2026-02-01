package com.mattwithabat.quickdeposit;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ToggleCommand implements CommandExecutor {
    private final DepositListener listener;

    public ToggleCommand(DepositListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command");
            return true;
        }

        Player player = (Player) sender;
        boolean currentState = listener.isToggled(player);
        listener.togglePlayer(player, !currentState);

        player.sendMessage(ChatColor.GOLD + "Quick deposit " + (!currentState ? ChatColor.GREEN + "enabled" : ChatColor.RED + "disabled"));

        return true;
    }
}
