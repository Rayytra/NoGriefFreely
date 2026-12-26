package io.github.rayytra.nogrieffreely.commands;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.util.StringUtil;

import io.github.rayytra.nogrieffreely.NoGriefFreely;

public class NoGriefCommand implements TabExecutor {
    private final NoGriefFreely plugin;
    private record SubCommand(String name, String description) {}

    private static final List<SubCommand> COMMANDS = List.of(
        new SubCommand("help", "Shows this list"),
        new SubCommand("info", "Shows the plugin's info"),
        new SubCommand("reload", "Reloads config.yml"));

    public NoGriefCommand(NoGriefFreely plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) return false;

        switch (args[0].toLowerCase()) {
            case "help" -> help(sender, label);
            case "info" -> info(sender);
            case "reload" -> reload(sender);
            default -> { return false; }
        }
        return true;
    }

    private void help(CommandSender sender, String label) {
        sender.sendRichMessage("<green>" + "-".repeat(35));
        sender.sendRichMessage("<green>Available NoGriefFreely commands:");

        for (SubCommand sub : COMMANDS) {
            sender.sendRichMessage("<aqua>/" + label + " " + sub.name() + " <gray>- " + sub.description());
        }
        sender.sendRichMessage("<green>" + "-".repeat(35));
    }

    private void info(CommandSender sender) {
        plugin.sendInfo(sender);
    }

    private void reload(CommandSender sender) {
        if (plugin.reload()) {
            sender.sendRichMessage("<green>NoGriefFreely reloaded.");
        } else {
            sender.sendRichMessage("<red>config.yml has a mistake in it, so nothing changed. Check the console.");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) return List.of();

        List<String> names = COMMANDS.stream().map(SubCommand::name).toList();
        return StringUtil.copyPartialMatches(args[0], names, new ArrayList<>());
    }
}
