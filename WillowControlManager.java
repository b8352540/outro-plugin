package com.relics.plugin.control;

import com.relics.plugin.RelicsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controla a mecanica da Reliquia da Willow.
 *
 * IMPORTANTE (limitacao tecnica real do Minecraft/Bukkit):
 * nao existe forma nativa de "pegar" literalmente o input do teclado/mouse
 * de outro jogador online real - cada cliente so envia movimento para o
 * proprio personagem. Para simular o efeito "voce controla ele", este
 * codigo usa a seguinte abordagem:
 *   - o corpo do alvo fica "congelado" (qualquer PlayerMoveEvent dele e
 *     revertido para a ultima posicao valida);
 *   - todo movimento que o CONTROLADOR faz com o proprio corpo e aplicado
 *     como um delta (dx, dy, dz) na posicao do alvo, entao andar/pular/olhar
 *     do controlador reflete no corpo do alvo em tempo real;
 *   - sprint e sneak tambem sao espelhados;
 *   - segurando SHIFT + clique direito o controlador abre o inventario
 *     real do alvo (pode navegar/mover itens).
 */
public class WillowControlManager implements Listener {

    private static class Session {
        final UUID controllerId;
        final UUID targetId;
        Location lastControllerLoc;
        Location targetFrozenLoc;
        BukkitTask endTask;

        Session(UUID controllerId, UUID targetId) {
            this.controllerId = controllerId;
            this.targetId = targetId;
        }
    }

    private final RelicsPlugin plugin;
    private final Map<UUID, Session> byController = new HashMap<>();
    private final Map<UUID, Session> byTarget = new HashMap<>();

    public WillowControlManager(RelicsPlugin plugin) { this.plugin = plugin; }

    public void startControl(Player controller, Player target) {
        if (byController.containsKey(controller.getUniqueId())) {
            controller.sendMessage("§cVocê já está controlando alguém.");
            return;
        }
        if (byTarget.containsKey(target.getUniqueId())) {
            controller.sendMessage("§cEsse jogador já está sendo controlado.");
            return;
        }

        Session session = new Session(controller.getUniqueId(), target.getUniqueId());
        session.lastControllerLoc = controller.getLocation().clone();
        session.targetFrozenLoc = target.getLocation().clone();

        byController.put(controller.getUniqueId(), session);
        byTarget.put(target.getUniqueId(), session);

        controller.sendMessage("§dVocê está controlando " + target.getName() + "! (Shift + clique direito abre o inventário dele)");
        target.sendMessage("§5A Willow tomou o controle do seu corpo por 30 segundos!");

        long durationTicks = plugin.getConfig().getLong("willow.control-duration", 30) * 20L;
        session.endTask = Bukkit.getScheduler().runTaskLater(plugin, () -> endControl(controller.getUniqueId()), durationTicks);
    }

    public void endControl(UUID controllerId) {
        Session session = byController.remove(controllerId);
        if (session == null) return;
        byTarget.remove(session.targetId);
        if (session.endTask != null) session.endTask.cancel();

        Player controller = Bukkit.getPlayer(controllerId);
        Player target = Bukkit.getPlayer(session.targetId);
        if (controller != null) {
            controller.sendMessage("§dO controle sobre " + (target != null ? target.getName() : "o jogador") + " terminou.");
        }
        if (target != null) {
            target.sendMessage("§5Você recuperou o controle do seu corpo.");
        }
    }

    public void endAll() {
        new ArrayList<>(byController.keySet()).forEach(this::endControl);
    }

    @EventHandler
    public void onControllerMove(PlayerMoveEvent e) {
        Session session = byController.get(e.getPlayer().getUniqueId());
        if (session == null || e.getTo() == null) return;

        Location from = session.lastControllerLoc;
        Location to = e.getTo();
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();
        session.lastControllerLoc = to.clone();

        Player target = Bukkit.getPlayer(session.targetId);
        if (target != null && (dx != 0 || dy != 0 || dz != 0 || to.getYaw() != from.getYaw() || to.getPitch() != from.getPitch())) {
            Location newTargetLoc = target.getLocation().add(dx, dy, dz);
            newTargetLoc.setYaw(to.getYaw());
            newTargetLoc.setPitch(to.getPitch());
            target.teleport(newTargetLoc);
            session.targetFrozenLoc = newTargetLoc.clone();
        }
    }

    @EventHandler
    public void onTargetMove(PlayerMoveEvent e) {
        Session session = byTarget.get(e.getPlayer().getUniqueId());
        if (session == null || session.targetFrozenLoc == null) return;
        Location to = e.getTo();
        if (to != null && to.distanceSquared(session.targetFrozenLoc) > 0.0009) {
            e.setTo(session.targetFrozenLoc.clone());
        }
    }

    @EventHandler
    public void onSprint(PlayerToggleSprintEvent e) {
        Session session = byController.get(e.getPlayer().getUniqueId());
        if (session == null) return;
        Player target = Bukkit.getPlayer(session.targetId);
        if (target != null) target.setSprinting(e.isSprinting());
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent e) {
        Session session = byController.get(e.getPlayer().getUniqueId());
        if (session == null) return;
        Player target = Bukkit.getPlayer(session.targetId);
        if (target != null) target.setSneaking(e.isSneaking());
    }

    @EventHandler
    public void onControllerInteract(PlayerInteractEvent e) {
        Session session = byController.get(e.getPlayer().getUniqueId());
        if (session == null) return;
        if (!e.getPlayer().isSneaking()) return;
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player target = Bukkit.getPlayer(session.targetId);
        if (target == null) return;
        e.getPlayer().openInventory(target.getInventory());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        if (byController.containsKey(id)) endControl(id);
        Session session = byTarget.remove(id);
        if (session != null) endControl(session.controllerId);
    }
}
