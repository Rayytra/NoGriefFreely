package io.github.rayytra.nogrieffreely.utils;

import io.github.rayytra.nogrieffreely.NoGriefFreely;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Material;

public final class BlockLists {
    private BlockLists() {}

    public static Set<Material> read(NoGriefFreely plugin, String path) {
        Set<Material> blocks = new HashSet<>();
        for (String name : plugin.getConfig().getStringList(path)) {
            int before = blocks.size();

            if (name.startsWith("*")) {
                String ending = name.substring(1).toUpperCase();
                for (Material material : Material.values()) {
                    if (material.name().endsWith(ending)) blocks.add(material);
                }
            }
            else {
                Material block = Material.matchMaterial(name);
                if (block != null) blocks.add(block);
            }

            if (blocks.size() == before) {
                plugin.getLogger().warning("Unknown or repeated block in " + path + ": " + name);
            }
        }
        return blocks;
    }
}
