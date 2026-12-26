package io.github.rayytra.nogrieffreely.listeners;

import java.util.Set;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

import io.github.rayytra.nogrieffreely.NoGriefFreely;
import io.github.rayytra.nogrieffreely.utils.BlockLists;
import io.github.rayytra.nogrieffreely.utils.PlacedEntities;

public final class WitherListener implements Listener{
    private final boolean enabled;
    private final int firstDistance;
    private final int extraDistance;
    private final int maxChecks;
    private final int maxRating;
    private final Set<Material> buildBlocks;

    public WitherListener(NoGriefFreely plugin) {
        FileConfiguration config = plugin.getConfig();
        enabled = config.getBoolean("wither-behaviour.enable-protection");
        firstDistance = config.getInt("wither-behaviour.first-distance");
        extraDistance = config.getInt("wither-behaviour.extra-distance");
        maxChecks = config.getInt("wither-behaviour.max-checks");
        maxRating = config.getInt("wither-behaviour.max-rating");
        buildBlocks = BlockLists.read(plugin, "wither-behaviour.build-blocks");
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (!enabled || event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.BUILD_WITHER) return;
        if (!isNearBuild(event.getLocation())) return;
        event.setCancelled(true);

        for (Player player : event.getLocation().getNearbyPlayers(16)) {
            player.sendRichMessage("<red>You cannot summon a wither this close to a build.");
        }
    }

    private boolean isNearBuild(Location center) {
        int rating = 0;
        int checked = -1;

        for (int check = 0; check < maxChecks; check++) {
            int distance = firstDistance + check * extraDistance;
            int found = countBuildBlocks(center, checked, distance, maxRating - rating)
                    + countBuildEntities(center, checked, distance);
            if (found == 0) return false;

            rating+=found;
            if (rating > maxRating) return true;
            checked = distance;
        }

        return false;
    }

    private int countBuildBlocks(Location center, int from, int to, int limit) {
        World world = center.getWorld();
        int minY = Math.max(center.getBlockY() - to, world.getMinHeight());
        int maxY = Math.min(center.getBlockY() + to, world.getMaxHeight() - 1);
        int found = 0;

        for (int x = center.getBlockX() - to; x <= center.getBlockX() + to; x++) {
            for (int z = center.getBlockZ() - to; z <= center.getBlockZ() + to; z++) {
                if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;
                boolean insideOld = Math.abs(x - center.getBlockX()) <= from && Math.abs(z - center.getBlockZ()) <= from;

                for (int y = minY; y <= maxY; y++) {
                    if (insideOld && Math.abs(y - center.getBlockY()) <= from) continue;
                    if (buildBlocks.contains(world.getType(x, y, z)) && ++found > limit) return found;
                }
            }
        }
        return found;
    }

    private int countBuildEntities(Location center, int from, int to) {
        int found = 0;

        for (Entity entity : center.getWorld().getNearbyEntities(center, to, to, to)) {
            if (entity instanceof ArmorStand stand && stand.isMarker()) continue;

            Location spot = entity.getLocation();
            int away = Math.max(Math.abs(spot.getBlockY() - center.getBlockY()),
                    Math.max(Math.abs(spot.getBlockX() - center.getBlockX()), Math.abs(spot.getBlockZ() - center.getBlockZ())));
            if (away <= from || away > to) continue;

            if (buildBlocks.contains(PlacedEntities.getItem(entity))) found++;
        }
        return found;
    }
}