package com.relics.plugin.gui;

import com.relics.plugin.RelicType;
import com.relics.plugin.RelicsPlugin;
import com.relics.plugin.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/**
 * GUI principal: /relics abre um bau (chest) mostrando as 6 reliquias.
 * Clicar em uma reliquia da o item correspondente ao jogador.
 * O USO da reliquia (efeito magico) acontece depois, com clique direito
 * segurando o item -> ver RelicEffectListener.
 */
public class RelicsMenuListener implements Listener {

    public static class Holder implements InventoryHolder {
        @Override public Inventory getInventory() { return null; }
    }

    private static final Holder HOLDER = new Holder();

    public RelicsMenuListener(RelicsPlugin plugin) { }

    public static void open(Player player) {
        Inventory inv = Bukkit.createInventory(HOLDER, 27, "§8Baú de Relíquias");
        int[] slots = {10, 11, 12, 14, 15, 16};
        RelicType[] types = RelicType.values();
        for (int i = 0; i < types.length && i < slots.length; i++) {
            inv.setItem(slots[i], ItemBuilder.buildRelic(types[i]));
        }
        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder)) return;
        e.setCancelled(true);
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null) return;
        RelicType type = ItemBuilder.getRelicType(clicked);
        if (type == null) return;
        if (!(e.getWhoClicked() instanceof Player player)) return;

        player.getInventory().addItem(ItemBuilder.buildRelic(type));
        player.sendMessage("§aVocê recebeu: " + type.getDisplayName());
    }
}
