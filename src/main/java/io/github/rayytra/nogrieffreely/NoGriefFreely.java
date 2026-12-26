package io.github.rayytra.nogrieffreely;

import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import io.github.rayytra.nogrieffreely.commands.NoGriefCommand;
import io.github.rayytra.nogrieffreely.listeners.ExplosionListener;
import io.github.rayytra.nogrieffreely.listeners.WitherListener;
import io.github.rayytra.nogrieffreely.utils.ConfigUpdater;

public class NoGriefFreely extends JavaPlugin {
    
    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigUpdater.update(this);
        reloadConfig();
        
        getCommand("nogrieffreely").setExecutor(new NoGriefCommand(this));
        startPlugin();
    }

    @Override
    public void onDisable() {

    }

    public boolean reload() {
        saveDefaultConfig();
        if (!ConfigUpdater.update(this)) return false;
        reloadConfig();

        HandlerList.unregisterAll(this);
        startPlugin();
        return true;
    }
    
    public void sendInfo(CommandSender sender) {
        sender.sendRichMessage("<green>" + "-".repeat(35));
        sender.sendRichMessage("<green>" + getPluginMeta().getDisplayName());
        sender.sendRichMessage("<green> By " + String.join(", ", getPluginMeta().getAuthors()));
        sender.sendRichMessage("");
        sender.sendRichMessage("<green>" + getPluginMeta().getDescription());
        sender.sendRichMessage("<green>" + "-".repeat(35));
    }

    private void startPlugin() {
        if (!getConfig().getBoolean("enable-protections")) {
            getLogger().warning("Protections are turned off in config.yml");
            return;
        }

        PluginManager manager = getServer().getPluginManager();
        manager.registerEvents(new ExplosionListener(this), this);
        manager.registerEvents(new WitherListener(this), this);
        sendInfo(getServer().getConsoleSender());
    }
}
