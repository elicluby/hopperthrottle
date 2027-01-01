package com.hopperthrottle.command;

import com.hopperthrottle.HopperThrottlePlugin;
import com.hopperthrottle.config.PluginConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.Locale;

/**
 * {@code /hopperthrottle reload} – re-reads config.yml.
 */
public final class ReloadCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("reload");

    private final HopperThrottlePlugin plugin;

    public ReloadCommand(HopperThrottlePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage(Component.text("Nutzung: /" + label + " reload", NamedTextColor.RED));
            return true;
        }

        plugin.reloadPlugin();
        PluginConfig config = plugin.config();

        sender.sendMessage(Component.text("HopperThrottle neu geladen.", NamedTextColor.GREEN));
        if (!config.throttlingEnabled()) {
            sender.sendMessage(Component.text("Drosselung ist aus (pickup-delay-ticks: 0).", NamedTextColor.GRAY));
        } else {
            sender.sendMessage(Component.text("Wartezeit: " + config.pickupDelayTicks() + " Ticks ("
                    + String.format(Locale.ROOT, "%.1f", config.pickupDelayTicks() / 20.0) + " s)", NamedTextColor.GRAY));
        }
        sender.sendMessage(Component.text("Welten: " + (config.enabledWorlds().isEmpty()
                ? "alle" : String.join(", ", config.enabledWorlds())), NamedTextColor.GRAY));
        sender.sendMessage(Component.text("Items: " + (config.onlyItemTypes().isEmpty()
                ? "alle"
                : String.join(", ", config.onlyItemTypes().stream().map(Material::name).toList())),
                NamedTextColor.GRAY));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return SUBCOMMANDS.stream().filter(name -> name.startsWith(prefix)).toList();
    }
}
