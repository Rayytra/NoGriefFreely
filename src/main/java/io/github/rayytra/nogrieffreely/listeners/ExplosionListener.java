package io.github.rayytra.nogrieffreely.listeners;

import io.github.rayytra.nogrieffreely.NoGriefFreely;
import io.github.rayytra.nogrieffreely.utils.BlockLists;
import io.github.rayytra.nogrieffreely.utils.PlacedEntities;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.tag.DamageTypeTags;

public class ExplosionListener implements Listener {
    private final Map<Material, Set<Material>> breakables = new HashMap<>();

    public ExplosionListener(NoGriefFreely plugin) {
        load(plugin, "tnt-behaviour", Material.TNT, Material.TNT_MINECART);
        load(plugin, "crystal-behaviour", Material.END_CRYSTAL);
        load(plugin, "anchor-behaviour", Material.RESPAWN_ANCHOR);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        Set<Material> breakable = breakableBy(event.getEntity());
        if (breakable == null) return;

        event.blockList().removeIf(block -> !breakable.contains(block.getType()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        Set<Material> breakable = breakables.get(event.getExplodedBlockState().getType());
        if (breakable == null) return;
        
        event.blockList().removeIf(block -> !breakable.contains(block.getType()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onHangingBreak(HangingBreakEvent event) {
        if (event.getCause() != HangingBreakEvent.RemoveCause.EXPLOSION) return;

        Entity explosive = null;
        if (event instanceof HangingBreakByEntityEvent byEntity) {
            explosive = byEntity.getDamageSource().getDirectEntity();
        }

        if (isProtected(event.getEntity(), explosive)) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!isExplosion(event.getDamageSource())) return;

        Entity explosive = event.getDamageSource().getDirectEntity();
        if (isProtected(event.getEntity(), explosive)) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onVehicleDamage(VehicleDamageEvent event) {
        if (!isExplosion(event.getDamageSource())) return;

        Entity explosive = event.getDamageSource().getDirectEntity();
        if (isProtected(event.getVehicle(), explosive)) event.setCancelled(true);
    }

    private void load(NoGriefFreely plugin, String section, Material... explosives) {
        if (!plugin.getConfig().getBoolean(section + ".enable-protection")) return;

        Set<Material> blockSet = BlockLists.read(plugin, section + ".breakable-blocks");

        for (Material explosive : explosives) {
            breakables.put(explosive, blockSet);
        }
    }

    private Set<Material> breakableBy(Entity explosive) {
        if (explosive == null) return breakables.get(Material.RESPAWN_ANCHOR);
        return breakables.get(Material.matchMaterial(explosive.getType().name()));
    }

    private boolean isExplosion(DamageSource source) {
        return DamageTypeTags.IS_EXPLOSION.isTagged(source.getDamageType());
    }

    private boolean isProtected(Entity entity, Entity explosive) {
        Material item = PlacedEntities.getItem(entity);
        if (item == null) return false;

        Set<Material> breakable = breakableBy(explosive);
        return breakable != null && !breakable.contains(item);
    }
}