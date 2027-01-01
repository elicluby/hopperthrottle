package com.hopperthrottle;

import com.hopperthrottle.command.ReloadCommand;
import com.hopperthrottle.config.PluginConfig;
import com.hopperthrottle.listener.CleanupListener;
import com.hopperthrottle.listener.PickupListener;
import com.hopperthrottle.logic.PickupThrottle;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Entry point of HopperThrottle.
 *
 * <p>Hoppers that have water directly above them may only collect an item once per configured
 * delay. Everything is driven by {@code InventoryPickupItemEvent}, so no hopper is scanned on
 * a per-tick basis.</p>
 */
public final class HopperThrottlePlugin extends JavaPlugin {

    /** Interval of the self-cleaning sweep (10 seconds). */
    private static final long SWEEP_PERIOD_TICKS = 200L;

    private PluginConfig config;
    private PickupThrottle throttle;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        throttle = new PickupThrottle();
        config = PluginConfig.load(this);

        getServer().getPluginManager().registerEvents(new PickupListener(this), this);
        getServer().getPluginManager().registerEvents(new CleanupListener(throttle), this);

        PluginCommand command = getCommand("hopperthrottle");
        if (command == null) {
            getLogger().warning("Command /hopperthrottle is missing from plugin.yml.");
        } else {
            ReloadCommand executor = new ReloadCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        // Drops pickup timestamps that can no longer block anything and entries of hoppers that
        // are gone or whose chunk is unloaded.
        getServer().getScheduler().runTaskTimer(this, this::sweep, SWEEP_PERIOD_TICKS, SWEEP_PERIOD_TICKS);

        getLogger().info("HopperThrottle enabled: " + config.describe());
    }

    @Override
    public void onDisable() {
        if (throttle != null) {
            throttle.clear();
        }
    }

    private void sweep() {
        if (config == null || throttle == null) {
            return;
        }
        int removed = throttle.sweep(config.pickupDelayTicks());
        if (removed > 0) {
            getLogger().fine("Removed " + removed + " stale hopper entries, " + throttle.size() + " left.");
        }
    }

    /** Reloads config.yml and replaces the active settings. */
    public void reloadPlugin() {
        reloadConfig();
        config = PluginConfig.load(this);
        getLogger().info("Config reloaded: " + config.describe());
    }

    public PluginConfig config() {
        return config;
    }

    public PickupThrottle throttle() {
        return throttle;
    }
}
