package com.hopperthrottle.listener;

import com.hopperthrottle.HopperThrottlePlugin;
import com.hopperthrottle.config.PluginConfig;
import com.hopperthrottle.logic.HopperKey;
import com.hopperthrottle.logic.PickupThrottle;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.entity.Item;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Throttles hopper pickups when water sits directly above the hopper.
 *
 * <p>Only this event is used, so no hopper has to be scanned every tick. The first pickup is
 * allowed, further attempts within the delay are cancelled; items can keep drifting in the
 * water and are collected by a later hopper or later again by this one.</p>
 */
public final class PickupListener implements Listener {

    private final HopperThrottlePlugin plugin;

    public PickupListener(HopperThrottlePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onInventoryPickupItem(InventoryPickupItemEvent event) {
        PluginConfig config = plugin.config();
        if (!config.throttlingEnabled()) {
            return;
        }

        Item item = event.getItem();
        if (item == null || !config.matchesItemType(item.getItemStack().getType())) {
            return;
        }

        Block hopper = hopperBlock(event.getInventory());
        if (hopper == null) {
            return;
        }
        if (!config.isWorldEnabled(hopper.getWorld().getName())) {
            return;
        }
        if (!hasWaterAbove(hopper)) {
            return;
        }

        PickupThrottle throttle = plugin.throttle();
        if (!throttle.tryPickup(HopperKey.of(hopper), config.pickupDelayTicks())) {
            event.setCancelled(true);
        }
    }

    /**
     * Resolves the hopper block behind the inventory.
     *
     * @return the hopper block, or null for hopper minecarts and other inventories
     */
    private Block hopperBlock(Inventory inventory) {
        InventoryHolder holder = inventory.getHolder();
        if (holder instanceof HopperMinecart) {
            // Minecarts are moving entities; a block above them says nothing about water.
            return null;
        }
        if (holder instanceof org.bukkit.block.Hopper hopper) {
            Block block = hopper.getBlock();
            return block.getType() == Material.HOPPER ? block : null;
        }
        // Fallback for implementations that report a generic holder.
        if (inventory.getLocation() == null) {
            return null;
        }
        Block block = inventory.getLocation().getBlock();
        return block.getType() == Material.HOPPER ? block : null;
    }

    /** True when the block above the hopper is water or a waterlogged block. */
    private boolean hasWaterAbove(Block hopper) {
        Block above = hopper.getRelative(BlockFace.UP);
        if (above.getType() == Material.WATER) {
            return true;
        }
        BlockData data = above.getBlockData();
        return data instanceof Waterlogged waterlogged && waterlogged.isWaterlogged();
    }
}
