package com.mattwithabat.quickdeposit;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DepositListener implements Listener {
    private final QuickDeposit plugin;
    private final Map<UUID, Boolean> toggledPlayers;

    public DepositListener(QuickDeposit plugin) {
        this.plugin = plugin;
        this.toggledPlayers = new HashMap<>();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack handItem = player.getInventory().getItemInMainHand();

        if (handItem == null || handItem.getType() == Material.AIR) return;

        if (plugin.getConfig().getBoolean("shift-click") && !event.getPlayer().isSneaking()) return;
        if (!plugin.getConfig().getBoolean("shift-click") && event.getPlayer().isSneaking()) return;

        Block block = event.getClickedBlock();
        if (!(block.getState() instanceof Chest)) return;

        if (!player.hasPermission("quickdeposit.use")) return;

        if (!toggledPlayers.getOrDefault(player.getUniqueId(), true)) return;

        Chest chest = (Chest) block.getState();
        Inventory chestInv = chest.getInventory();
        Inventory playerInv = player.getInventory();

        int deposited = depositItems(handItem, chestInv, playerInv);

        if (deposited > 0) {
            event.setCancelled(true);

            if (plugin.getConfig().getBoolean("message-enabled")) {
                player.sendMessage(ChatColor.GREEN + "Deposited " + deposited + " " + handItem.getType().name().toLowerCase().replace("_", " "));
            }

            if (plugin.getConfig().getBoolean("sound-enabled")) {
                String soundName = plugin.getConfig().getString("sound", "ENTITY_ITEM_PICKUP");
                try {
                    Sound sound = Sound.valueOf(soundName);
                    player.playSound(player.getLocation(), sound, 0.5f, 1.0f);
                } catch (IllegalArgumentException ignored) {}
            }
        }
    }

    private int depositItems(ItemStack item, Inventory chestInv, Inventory playerInv) {
        Material type = item.getType();
        int amount = item.getAmount();
        int deposited = 0;

        for (int slot = 0; slot < playerInv.getSize(); slot++) {
            ItemStack slotItem = playerInv.getItem(slot);
            if (slotItem != null && slotItem.getType() == type) {
                int space = getFreeSpace(chestInv, type);
                int toDeposit = Math.min(space, slotItem.getAmount());
                int remaining = slotItem.getAmount() - toDeposit;

                if (toDeposit > 0) {
                    chestInv.addItem(new ItemStack(type, toDeposit));
                    slotItem.setAmount(remaining);
                    deposited += toDeposit;
                }

                if (deposited >= amount) break;
            }
        }

        return deposited;
    }

    private int getFreeSpace(Inventory inv, Material type) {
        int free = 0;
        ItemStack[] contents = inv.getStorageContents();

        for (ItemStack item : contents) {
            if (item == null || item.getType() == Material.AIR) {
                free += type.getMaxStackSize();
            } else if (item.getType() == type && item.getAmount() < item.getMaxStackSize()) {
                free += (item.getMaxStackSize() - item.getAmount());
            }
        }

        return free;
    }

    public void togglePlayer(Player player, boolean enabled) {
        toggledPlayers.put(player.getUniqueId(), enabled);
    }

    public boolean isToggled(Player player) {
        return toggledPlayers.getOrDefault(player.getUniqueId(), true);
    }
}
