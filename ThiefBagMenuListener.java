package com.relics.plugin.gui;

import com.relics.plugin.RelicType;
import com.relics.plugin.RelicsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.UUID;

/**
 * GUI da Bolsa do Ladrao: mostra uma copia do inventario do alvo.
 * O primeiro clique em um item real o remove do alvo e da ao ladrao.
 */
public class ThiefBagMenuListener implements Listener {

    public static class Holder implements InventoryHolder {
        final UUID thief;
        final UUID target;
        Holder(UUID thief, UUID target) { this.thief = thief; this.target = target; }
        @Override public Inventory getInventory() { return null; }
    }

    private final RelicsPlugin plugin;
    public ThiefBagMenuListener(RelicsPlugin plugin) { this.plugin = plugin; }

    public static void open(Player thief, Player target) {
        Holder holder = new Holder(thief.getUniqueId(), target.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 36, "§8Inventário de " + target.getName());
        ItemStack[] contents = target.getInventory().getStorageContents();
        for (int i = 0; i < contents.length && i < 36; i++) {
            if (contents[i] != null) inv.setItem(i, contents[i].clone());
        }
        thief.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder holder)) return;
        e.setCancelled(true);
        int slot = e.getSlot();
        if (slot < 0 || slot >= 36) return;
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) return;

        Player thief = Bukkit.getPlayer(holder.thief);
        Player target = Bukkit.getPlayer(holder.target);
        if (thief == null || target == null) return;

        ItemStack[] targetContents = target.getInventory().getStorageContents();
        if (slot >= targetContents.length || targetContents[slot] == null) return;

        ItemStack stolen = targetContents[slot].clone();
        targetContents[slot] = null;
        target.getInventory().setStorageContents(targetContents);
        thief.getInventory().addItem(stolen);
        thief.sendMessage("§aVocê roubou: " + stolen.getType());
        target.sendMessage("§cAlguém roubou um item do seu inventário!");

        thief.closeInventory();

        int duration = (int) plugin.getConfig().getLong("thief.steal-invisibility-duration", 30) * 20;
        thief.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, duration, 0, false, false));

        long cooldown = plugin.getConfig().getLong("cooldowns.thief", 45);
        plugin.cooldowns().setCooldown(thief.getUniqueId(), RelicType.THIEF_BAG.getId(), cooldown);
    }
}
