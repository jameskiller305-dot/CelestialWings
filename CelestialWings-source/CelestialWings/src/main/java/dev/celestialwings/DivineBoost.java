package dev.celestialwings;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** The Divine Boost ability: cooldown handling, the launch and its effects. */
public final class DivineBoost {

    private final CelestialWingsPlugin plugin;
    private final Map<UUID, Long> readyAt = new HashMap<>();

    public DivineBoost(CelestialWingsPlugin plugin) {
        this.plugin = plugin;
    }

    public void forget(UUID id) {
        readyAt.remove(id);
    }

    /** @return true if the boost fired. */
    public boolean tryActivate(Player player) {
        long now = System.currentTimeMillis();
        long cooldownMs = (long) (plugin.getConfig().getDouble("cooldown-seconds", 8.0) * 1000.0);

        Long ready = readyAt.get(player.getUniqueId());
        if (ready != null && now < ready) {
            // Ignore the duplicate event from the second hand within the same click
            if (ready - now < cooldownMs - 150) {
                double left = (ready - now) / 1000.0;
                player.sendActionBar(Component.text(
                        String.format(Locale.ROOT, "Divine Boost recharging... %.1fs", left),
                        NamedTextColor.GRAY));
            }
            return false;
        }

        readyAt.put(player.getUniqueId(), now + cooldownMs);

        Effects.flash(player);
        startBoost(player);

        // "Ready" ping when the cooldown is over
        long cooldownTicks = Math.max(1L, cooldownMs / 50L);
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline() && WingsItem.isWings(player.getInventory().getChestplate())) {
                player.sendActionBar(Component.text("Divine Boost ready", TextColor.color(0xFFD24A)));
                player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.6f, 2.0f);
            }
        }, cooldownTicks);

        return true;
    }

    private void startBoost(Player player) {
        final double strength = plugin.getConfig().getDouble("boost-strength", 1.8);
        final int boostTicks = plugin.getConfig().getInt("boost-ticks", 15);
        final int wingsTicks = plugin.getConfig().getInt("wings-ticks", 14);

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                int now = tick++;
                if (!player.isOnline() || !player.isGliding() || now >= boostTicks) {
                    cancel();
                    return;
                }

                Vector dir = player.getLocation().getDirection().normalize();

                // Same acceleration formula a firework rocket uses, with a configurable target speed
                Vector cur = player.getVelocity();
                Vector accel = dir.clone().multiply(0.1)
                        .add(dir.clone().multiply(strength).subtract(cur).multiply(0.5));
                player.setVelocity(cur.add(accel));

                Effects.boostTrail(player, dir);
                if (now < wingsTicks && now % 2 == 0) {
                    Effects.wings(player, dir, now);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
