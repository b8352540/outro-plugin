package com.relics.plugin.listeners;

import com.relics.plugin.RelicType;
import com.relics.plugin.RelicsPlugin;
import com.relics.plugin.gui.ThiefBagMenuListener;
import com.relics.plugin.gui.WillowMenuListener;
import com.relics.plugin.util.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Dispara o efeito magico de cada reliquia quando o jogador clica com o
 * botao direito segurando o item correspondente.
 */
public class RelicEffectListener implements Listener {

    private final RelicsPlugin plugin;
    private final Random random = new Random();

    public RelicEffectListener(RelicsPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = e.getItem();
        RelicType type = ItemBuilder.getRelicType(item);
        if (type == null) return;

        Player player = e.getPlayer();

        switch (type) {
            case BONE -> useBone(player);
            case WILLOW -> useWillow(player);
            case THIEF_BAG -> useThiefBag(player);
            case ROCKET_ELYTRA -> useRocketElytra(player);
            case FLUX_MACE -> plugin.fluxMace().onUse(player);
            case LEGENDARY_HARNESS -> plugin.ghasts().toggle(player);
        }
    }

    private boolean checkCooldown(Player player, RelicType type) {
        long remaining = plugin.cooldowns().getRemaining(player.getUniqueId(), type.getId());
        if (remaining > 0) {
            player.sendMessage("§cAguarde " + (remaining / 1000 + 1) + "s para usar " + type.getDisplayName() + " §cnovamente.");
            return false;
        }
        return true;
    }

    private long cd(String path, long def) {
        return plugin.getConfig().getLong(path, def);
    }

    // 1) Reliquia do Osso
    private void useBone(Player player) {
        if (!checkCooldown(player, RelicType.BONE)) return;

        World world = player.getWorld();
        Location loc = player.getLocation();
        for (int i = 0; i < 10; i++) {
            Location spawnLoc = loc.clone().add(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            Wolf wolf = (Wolf) world.spawnEntity(spawnLoc, EntityType.WOLF);
            wolf.setTamed(true);
            wolf.setOwner(player);
            wolf.setTarget(null);
        }
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 200, 0));
        world.spawnParticle(Particle.BONE_MEAL, loc, 30, 1, 1, 1);
        world.playSound(loc, Sound.ENTITY_WOLF_HOWL, 1f, 1f);

        plugin.cooldowns().setCooldown(player.getUniqueId(), RelicType.BONE.getId(), cd("cooldowns.bone", 150));
    }

    // 2) Reliquia da Willow
    private void useWillow(Player player) {
        if (!checkCooldown(player, RelicType.WILLOW)) return;
        WillowMenuListener.open(player);
        plugin.cooldowns().setCooldown(player.getUniqueId(), RelicType.WILLOW.getId(), cd("cooldowns.willow", 240));
    }

    // 3) Bolsa do Ladrao
    private void useThiefBag(Player player) {
        if (!checkCooldown(player, RelicType.THIEF_BAG)) return;

        RayTraceResult ray = player.rayTraceEntities(6, entity -> entity instanceof Player && entity != player);
        Player target = (ray != null && ray.getHitEntity() instanceof Player p) ? p : null;

        if (target != null) {
            // O cooldown e a invisibilidade sao aplicados dentro do ThiefBagMenuListener
            // apos o jogador de fato escolher o item roubado.
            ThiefBagMenuListener.open(player, target);
        } else {
            ItemStack loot = randomVanillaItem();
            player.getInventory().addItem(loot);
            player.sendMessage("§7Ninguém à vista... você encontrou um item aleatório!");
            applyInvisibility(player);
            plugin.cooldowns().setCooldown(player.getUniqueId(), RelicType.THIEF_BAG.getId(), cd("cooldowns.thief", 45));
        }
    }

    private void applyInvisibility(Player player) {
        int duration = (int) plugin.getConfig().getLong("thief.steal-invisibility-duration", 30) * 20;
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, duration, 0, false, false));
    }

    private ItemStack randomVanillaItem() {
        Material[] pool = {
                Material.DIAMOND, Material.IRON_INGOT, Material.GOLD_INGOT, Material.EMERALD,
                Material.APPLE, Material.BOW, Material.IRON_SWORD, Material.SHIELD,
                Material.ENDER_PEARL, Material.GOLDEN_APPLE, Material.CROSSBOW, Material.TRIDENT
        };
        Material mat = pool[random.nextInt(pool.length)];
        ItemStack item = new ItemStack(mat);

        if (random.nextBoolean()) {
            List<Enchantment> applicable = Arrays.stream(Enchantment.values())
                    .filter(ench -> ench.canEnchantItem(item))
                    .toList();
            if (!applicable.isEmpty()) {
                Enchantment ench = applicable.get(random.nextInt(applicable.size()));
                int level = 1 + random.nextInt(Math.max(1, ench.getMaxLevel()));
                item.addUnsafeEnchantment(ench, level);
            }
        }
        return item;
    }

    // 4) Elytra do Foguete
    private void useRocketElytra(Player player) {
        if (!player.isGliding()) {
            player.sendMessage("§cVocê precisa estar planando para usar a Elytra do Foguete!");
            return;
        }
        long remaining = plugin.cooldowns().getRemaining(player.getUniqueId(), RelicType.ROCKET_ELYTRA.getId());
        if (remaining > 0) return;

        Vector dir = player.getLocation().getDirection().normalize().multiply(1.4);
        player.setVelocity(player.getVelocity().add(dir.add(new Vector(0, 0.4, 0))));
        player.getWorld().spawnParticle(Particle.FIREWORK, player.getLocation(), 40, 0.3, 0.3, 0.3, 0.05);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1f, 1f);

        plugin.cooldowns().setCooldown(player.getUniqueId(), RelicType.ROCKET_ELYTRA.getId(), cd("cooldowns.rocket-elytra", 3));
    }
}
