package com.hopperthrottle.logic;

import org.bukkit.block.Block;

import java.util.UUID;

/**
 * Immutable identity of a hopper block.
 *
 * <p>{@link org.bukkit.Location} must not be used as map key: it is mutable and its yaw/pitch
 * would split one hopper into several keys.</p>
 */
public record HopperKey(UUID worldId, int x, int y, int z) {

    public static HopperKey of(Block block) {
        return new HopperKey(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
    }

    public int chunkX() {
        return x >> 4;
    }

    public int chunkZ() {
        return z >> 4;
    }
}
