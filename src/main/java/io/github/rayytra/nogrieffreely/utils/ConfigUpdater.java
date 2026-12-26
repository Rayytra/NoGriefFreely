package io.github.rayytra.nogrieffreely.utils;

import java.io.File;
import java.io.IOException;

import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import io.github.rayytra.nogrieffreely.NoGriefFreely;

public class ConfigUpdater {
    private ConfigUpdater() {}

    public static boolean update(NoGriefFreely plugin) {
        File file = new File(plugin.getDataFolder(), "config.yml");
        YamlConfiguration config = new YamlConfiguration();

        try {
            config.load(file);
        } catch (IOException | InvalidConfigurationException e) {
            plugin.getLogger().severe("Can't read config.yml: " + e.getMessage());
            return false;
        }

        Configuration defaults = plugin.getConfig().getDefaults();
        boolean changed = false;

        for (String path : defaults.getKeys(true)) {
            if (config.contains(path)) continue;

            if (defaults.isConfigurationSection(path)) {
                config.createSection(path);
            } else {
                config.set(path, defaults.get(path));
                plugin.getLogger().info("Added a new setting to config.yml: " + path);
            }
            config.setComments(path, defaults.getComments(path));
            config.setInlineComments(path, defaults.getInlineComments(path));
            changed = true;
        }

        if (!changed) return true;

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Can't save config.yml: " + e.getMessage());
        }
        return true;
    }
}
