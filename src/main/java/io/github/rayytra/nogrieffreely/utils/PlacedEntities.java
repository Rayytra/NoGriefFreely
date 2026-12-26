package io.github.rayytra.nogrieffreely.utils;

import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Boat;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.LeashHitch;
import org.bukkit.entity.Minecart;

public final class PlacedEntities {
    private PlacedEntities() {}

    public static Material getItem(Entity entity) {
        if (entity instanceof LeashHitch) return Material.LEAD;

        boolean placed = entity instanceof Hanging
                || entity instanceof ArmorStand
                || entity instanceof Minecart
                || entity instanceof Boat
                || entity instanceof EnderCrystal;

        return placed ? Material.matchMaterial(entity.getType().name()) : null;
    }
}