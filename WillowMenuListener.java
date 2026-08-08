package com.relics.plugin.gui;

import com.relics.plugin.RelicsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * GUI estilo bau da Reliquia da Willow: cabecas dos jogadores online.
 * Clicar em uma cabeca inicia o "controle" daquele jogador.
 */
public class WillowMenuListener implements Listener {

    public static class Holder implements InventoryHolder {
        final Map<Integer, UUID> slotToPlayer = new HashMap<>();
        @Override public Inventory getInventory() { return null; }
    }

    private final RelicsPlugin plugin;
    public WillowMenuListener(RelicsPlugin plugin) { this.plugin = plugin; }

    public static void open(Player viewer) {
        Holder holder = new Holder();
        Collection<? extends Player> online = Bukkit.getOnlinePlayers();
        int size = Math.max(9, (int) (Math.ceil(online.size() / 9.0) * 9));
        size = Math.min(size, 54);
        Inventory inv = Bukkit.createInventory(holder, size, "§5Controlar Jogador");

        int slot = 0;
        for (Player p : online) {
            if (p.equals(viewer)) continue;
            if (slot >= inv.getSize()) break;
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(p);
            meta.setDisplayName("§d" + p.getName());
            head.setItemMeta(meta);
            inv.setItem(slot, head);
            holder.slotToPlayer.put(slot, p.getUniqueId());
            slot++;
        }
        viewer.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder holder)) return;
        e.setCancelled(true);
        UUID targetId = holder.slotToPlayer.get(e.getSlot());
        if (targetId == null) return;
        Player target = Bukkit.getPlayer(targetId);
        if (target == null || !(e.getWhoClicked() instanceof Player viewer)) return;

        viewer.closeInventory();
        plugin.willowControl().startControl(viewer, target);
    }
}
