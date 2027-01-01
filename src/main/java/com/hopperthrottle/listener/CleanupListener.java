package com.hopperthrottle.listener;

import com.hopperthrottle.logic.HopperKey;
import com.hopperthrottle.logic.PickupThrottle;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

/**
 * Keeps the throttle map small: entries of unloaded chunks and broken hoppers are dropped right
 * away instead of waiting for the next sweep.
 */
public final class CleanupListener implements Listener {

    private final PickupThrottle throttle;

    public CleanupListener(PickupThrottle throttle) {
        this.throttle = throttle;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChunkUnload(ChunkUnloadEvent event) {
        throttle.forgetChunk(event.getWorld().getUID(), event.getChunk().getX(), event.getChunk().getZ());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() == Material.HOPPER) {
            throttle.forget(HopperKey.of(event.getBlock()));
        }
    }
}
