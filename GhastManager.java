package com.relics.plugin.control;

import com.relics.plugin.RelicsPlugin;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Arreio Lendario: invoca um Happy Ghast (menor e mais rapido) montavel.
 * Requer Paper 1.21.6+ (entidade Happy Ghast).
 */
public class GhastManager {

    private final Map<UUID, HappyGhast> activeGhasts = new HashMap<>();
    private final RelicsPlugin plugin;

    public GhastManager(RelicsPlugin plugin) { this.plugin = plugin; }

    public void toggle(Player player) {
        UUID id = player.getUniqueId();
        if (activeGhasts.containsKey(id)) {
            dismiss(player);
            return;
        }

        long remaining = plugin.cooldowns().getRemaining(id, "harness");
        if (remaining > 0) {
            player.sendMessage("§cAguarde " + (remaining / 1000 + 1) + "s para invocar de novo.");
            return;
        }

        Location loc = player.getLocation();
        HappyGhast ghast = (HappyGhast) loc.getWorld().spawnEntity(loc, EntityType.HAPPY_GHAST);

        double scale = plugin.getConfig().getDouble("harness.scale", 0.5);
        double speedMult = plugin.getConfig().getDouble("harness.speed-multiplier", 2.5);

        AttributeInstance scaleAttr = ghast.getAttribute(Attribute.SCALE);
        if (scaleAttr != null) scaleAttr.setBaseValue(scale);

        AttributeInstance flySpeed = ghast.getAttribute(Attribute.FLYING_SPEED);
        if (flySpeed != null) flySpeed.setBaseValue(flySpeed.getBaseValue() * speedMult);

        AttributeInstance moveSpeed = ghast.getAttribute(Attribute.MOVEMENT_SPEED);
        if (moveSpeed != null) moveSpeed.setBaseValue(moveSpeed.getBaseValue() * speedMult);

        ghast.setTamed(true);
        ghast.addPassenger(player);

        activeGhasts.put(id, ghast);
        player.sendMessage("§eSeu Happy Ghast lendário foi invocado!");

        long cooldown = plugin.getConfig().getLong("cooldowns.legendary-harness", 60);
        plugin.cooldowns().setCooldown(id, "harness", cooldown);
    }

    public void dismiss(Player player) {
        HappyGhast ghast = activeGhasts.remove(player.getUniqueId());
        if (ghast == null) return;
        ghast.getWorld().spawnParticle(Particle.SQUID_INK, ghast.getLocation(), 40, 0.5, 0.5, 0.5, 0.05);
        ghast.remove();
        player.sendMessage("§eSeu Happy Ghast foi dispensado.");
    }

    public void removeAll() {
        activeGhasts.values().forEach(g -> { if (g.isValid()) g.remove(); });
        activeGhasts.clear();
    }
}
