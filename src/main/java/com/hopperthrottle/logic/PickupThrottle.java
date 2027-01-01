package com.hopperthrottle.logic;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Remembers when each hopper last collected an item and enforces the configured delay.
 *
 * <p>All access happens on the main thread (event handler and scheduler task), so a plain
 * HashMap is enough. Entries older than the delay no longer block anything and are removed by
 * {@link #sweep(int)}, together with hoppers that disappeared or whose chunk unloaded.</p>
 */
public final class PickupThrottle {

    private final Map<HopperKey, Long> lastPickup = new HashMap<>();

    /**
     * Returns true when the hopper may pick up now; a successful pickup is recorded.
     */
    public boolean tryPickup(HopperKey key, int delayTicks) {
        long now = Bukkit.getCurrentTick();
        Long last = lastPickup.get(key);
        if (last == null || now - last >= delayTicks) {
            lastPickup.put(key, now);
            return true;
        }
        return false;
    }

    public void forget(HopperKey key) {
        lastPickup.remove(key);
    }

    /** Drops all entries of one chunk, used when that chunk is unloaded. */
    public void forgetChunk(UUID worldId, int chunkX, int chunkZ) {
        lastPickup.keySet().removeIf(key -> key.worldId().equals(worldId)
                && key.chunkX() == chunkX
                && key.chunkZ() == chunkZ);
    }

    public int size() {
        return lastPickup.size();
    }

    public void clear() {
        lastPickup.clear();
    }

    /**
     * Removes entries that cannot block a pickup anymore: expired delays, hoppers that are gone
     * and hoppers in unloaded chunks.
     *
     * @return number of removed entries
     */
    public int sweep(int delayTicks) {
        long now = Bukkit.getCurrentTick();
        int removed = 0;
        Iterator<Map.Entry<HopperKey, Long>> iterator = lastPickup.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<HopperKey, Long> entry = iterator.next();
            HopperKey key = entry.getKey();

            if (now - entry.getValue() >= delayTicks) {
                iterator.remove();
                removed++;
                continue;
            }

            World world = Bukkit.getWorld(key.worldId());
            if (world == null || !world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
                // The chunk may come back later; starting with a fresh timer is harmless and
                // keeps the map free of entries for unloaded areas.
                iterator.remove();
                removed++;
                continue;
            }

            if (world.getBlockAt(key.x(), key.y(), key.z()).getType() != Material.HOPPER) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }
}
