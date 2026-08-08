package com.relics.plugin.util;

import com.relics.plugin.RelicType;
import com.relics.plugin.RelicsPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class ItemBuilder {

    public static ItemStack buildRelic(RelicType type) {
        ItemStack item = new ItemStack(type.getMaterial());
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(type.getDisplayName());
        meta.setLore(type.getLore());
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);
        NamespacedKey key = RelicsPlugin.relicKey();
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, type.getId());
        item.setItemMeta(meta);
        return item;
    }

    public static RelicType getRelicType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        NamespacedKey key = RelicsPlugin.relicKey();
        String id = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (id == null) return null;
        return RelicType.byId(id);
    }
}
