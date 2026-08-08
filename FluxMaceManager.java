package com.relics.plugin.control;

import com.relics.plugin.RelicsPlugin;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Clava do Fluxo: 1o clique = impulso para cima; 2o clique = dash na
 * direcao do olhar. Sem dano de queda apos o uso (dentro da janela de tempo).
 */
public class FluxMaceManager implements Listener {

    private enum State { NONE, LAUNCHED }

    private final Map<UUID, State> states = new HashMap<>();
    private final Map<UUID, Long> noFallDamageUntil = new HashMap<>();
    private final RelicsPlugin plugin;

    public FluxMaceManager(RelicsPlugin plugin) { this.plugin = plugin; }

    public void onUse(Player player) {
        long remaining = plugin.cooldowns().getRemaining(player.getUniqueId(), "flux_mace");
        if (remaining > 0) {
            player.sendMessage("§cAguarde " + (remaining / 1000 + 1) + "s para usar de novo.");
            return;
        }

        State state = states.getOrDefault(player.getUniqueId(), State.NONE);
        double launchVel = plugin.getConfig().getDouble("flux-mace.launch-velocity", 1.4);
        double dashVel = plugin.getConfig().getDouble("flux-mace.dash-velocity", 1.8);
        long windowSeconds = plugin.getConfig().getLong("flux-mace.dash-window-seconds", 5);

        if (state == State.NONE) {
            player.setVelocity(new Vector(0, launchVel, 0));
            player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation(), 40, 0.4, 0.8, 0.4, 0.02);
            states.put(player.getUniqueId(), State.LAUNCHED);
            markNoFallDamage(player, windowSeconds + 5);
        } else {
            Vector dir = player.getLocation().getDirection().normalize().multiply(dashVel);
            player.setVelocity(dir);
            player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 25, 0.3, 0.3, 0.3, 0.05);
            states.put(player.getUniqueId(), State.NONE);
            markNoFallDamage(player, windowSeconds);
        }

        long cooldown = plugin.getConfig().getLong("cooldowns.flux-mace", 8);
        plugin.cooldowns().setCooldown(player.getUniqueId(), "flux_mace", cooldown);
    }

    private void markNoFallDamage(Player player, long seconds) {
        noFallDamageUntil.put(player.getUniqueId(), System.currentTimeMillis() + seconds * 1000L);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (!(e.getEntity() instanceof Player player)) return;
        Long until = noFallDamageUntil.get(player.getUniqueId());
        if (until != null && System.currentTimeMillis() <= until) {
            e.setCancelled(true);
        }
    }
}
