package dev.celestialwings;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.PlayerInventory;

public final class WingsListener implements Listener {

    private final CelestialWingsPlugin plugin;
    private final DivineBoost boost;

    public WingsListener(CelestialWingsPlugin plugin, DivineBoost boost) {
        this.plugin = plugin;
        this.boost = boost;
    }

    private boolean canUse(Player p) {
        return p.isGliding()
                && p.hasPermission("celestialwings.use")
                && WingsItem.isWings(p.getInventory().getChestplate());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Action a = e.getAction();
        if (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK) return;
        if (!plugin.getConfig().getBoolean("activation.right-click", true)) return;

        Player p = e.getPlayer();
        if (!canUse(p)) return;

        // Leave firework rockets alone so they keep working normally
        PlayerInventory inv = p.getInventory();
        if (inv.getItemInMainHand().getType() == Material.FIREWORK_ROCKET
                || inv.getItemInOffHand().getType() == Material.FIREWORK_ROCKET) return;

        boost.tryActivate(p);
    }

    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent e) {
        if (!plugin.getConfig().getBoolean("activation.swap-key", true)) return;

        Player p = e.getPlayer();
        if (!canUse(p)) return;

        e.setCancelled(true);
        boost.tryActivate(p);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        boost.forget(e.getPlayer().getUniqueId());
    }
}
