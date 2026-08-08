package com.relics.plugin;

import com.relics.plugin.control.FluxMaceManager;
import com.relics.plugin.control.GhastManager;
import com.relics.plugin.control.WillowControlManager;
import com.relics.plugin.gui.RelicsMenuListener;
import com.relics.plugin.gui.ThiefBagMenuListener;
import com.relics.plugin.gui.WillowMenuListener;
import com.relics.plugin.listeners.RelicEffectListener;
import com.relics.plugin.util.CooldownManager;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class RelicsPlugin extends JavaPlugin {

    private static RelicsPlugin instance;
    private static NamespacedKey relicKey;

    private CooldownManager cooldownManager;
    private WillowControlManager willowControlManager;
    private FluxMaceManager fluxMaceManager;
    private GhastManager ghastManager;

    @Override
    public void onEnable() {
        instance = this;
        relicKey = new NamespacedKey(this, "relic_id");
        saveDefaultConfig();

        cooldownManager = new CooldownManager();
        willowControlManager = new WillowControlManager(this);
        fluxMaceManager = new FluxMaceManager(this);
        ghastManager = new GhastManager(this);

        getServer().getPluginManager().registerEvents(new RelicsMenuListener(this), this);
        getServer().getPluginManager().registerEvents(new WillowMenuListener(this), this);
        getServer().getPluginManager().registerEvents(new ThiefBagMenuListener(this), this);
        getServer().getPluginManager().registerEvents(new RelicEffectListener(this), this);
        getServer().getPluginManager().registerEvents(willowControlManager, this);
        getServer().getPluginManager().registerEvents(fluxMaceManager, this);

        getLogger().info("RelicsPlugin habilitado! Use /relics2 para abrir o baú de relíquias.");
    }

    @Override
    public void onDisable() {
        if (willowControlManager != null) willowControlManager.endAll();
        if (ghastManager != null) ghastManager.removeAll();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Apenas jogadores podem usar este comando.");
            return true;
        }
        if (command.getName().equalsIgnoreCase("relics2")) {
            RelicsMenuListener.open(player);
            return true;
        }
        return false;
    }

    public static RelicsPlugin get() { return instance; }
    public static NamespacedKey relicKey() { return relicKey; }

    public CooldownManager cooldowns() { return cooldownManager; }
    public WillowControlManager willowControl() { return willowControlManager; }
    public FluxMaceManager fluxMace() { return fluxMaceManager; }
    public GhastManager ghasts() { return ghastManager; }
}
