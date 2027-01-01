package com.hopperthrottle.config;

import com.hopperthrottle.HopperThrottlePlugin;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Snapshot of config.yml. Instances are immutable; a reload creates a new one.
 */
public final class PluginConfig {

    /** Upper bound for pickup-delay-ticks (one hour). */
    private static final int MAX_DELAY_TICKS = 72_000;

    private final int pickupDelayTicks;
    private final Set<String> enabledWorlds;
    private final Set<Material> onlyItemTypes;

    private PluginConfig(int pickupDelayTicks, Set<String> enabledWorlds, Set<Material> onlyItemTypes) {
        this.pickupDelayTicks = pickupDelayTicks;
        this.enabledWorlds = enabledWorlds;
        this.onlyItemTypes = onlyItemTypes;
    }

    /**
     * Reads the configuration, clamps the delay and resolves the item list.
     */
    public static PluginConfig load(HopperThrottlePlugin plugin) {
        FileConfiguration file = plugin.getConfig();

        int delay = file.getInt("pickup-delay-ticks", 20);
        if (delay < 0) {
            plugin.getLogger().warning("pickup-delay-ticks is negative, using 0 (throttling off).");
            delay = 0;
        } else if (delay > MAX_DELAY_TICKS) {
            plugin.getLogger().warning("pickup-delay-ticks is above " + MAX_DELAY_TICKS
                    + ", clamping to " + MAX_DELAY_TICKS + ".");
            delay = MAX_DELAY_TICKS;
        }

        Set<String> worlds = new LinkedHashSet<>();
        List<String> worldNames = file.getStringList("enabled-worlds");
        for (String raw : worldNames) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            // World names are matched case-insensitively.
            worlds.add(raw.trim().toLowerCase(Locale.ROOT));
        }

        Set<Material> types = EnumSet.noneOf(Material.class);
        List<String> typeNames = file.getStringList("only-item-types");
        for (String raw : typeNames) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            Material material = Material.matchMaterial(raw.trim());
            if (material == null || !material.isItem()) {
                plugin.getLogger().warning("Unknown material in only-item-types: " + raw);
                continue;
            }
            types.add(material);
        }

        return new PluginConfig(delay, Collections.unmodifiableSet(worlds), Collections.unmodifiableSet(types));
    }

    /** False when pickup-delay-ticks is 0, which turns throttling off completely. */
    public boolean throttlingEnabled() {
        return pickupDelayTicks > 0;
    }

    public int pickupDelayTicks() {
        return pickupDelayTicks;
    }

    /** True when the world is configured or the list is empty (all worlds). */
    public boolean isWorldEnabled(String worldName) {
        return enabledWorlds.isEmpty() || enabledWorlds.contains(worldName.toLowerCase(Locale.ROOT));
    }

    /** True when the item type is configured or the list is empty (all items). */
    public boolean matchesItemType(Material material) {
        return onlyItemTypes.isEmpty() || onlyItemTypes.contains(material);
    }

    public Set<Material> onlyItemTypes() {
        return onlyItemTypes;
    }

    /** World names in config order, lower case. */
    public Set<String> enabledWorlds() {
        return enabledWorlds;
    }

    public String describe() {
        String worlds = enabledWorlds.isEmpty() ? "all worlds" : String.join(", ", enabledWorlds);
        String items = onlyItemTypes.isEmpty() ? "all items" : String.join(", ",
                onlyItemTypes.stream().map(Material::name).toList());
        return "pickup-delay-ticks=" + pickupDelayTicks + ", worlds=[" + worlds + "], items=[" + items + "]";
    }
}
