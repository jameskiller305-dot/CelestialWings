package dev.celestialwings;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/** All particle and sound effects for the Celestial Wings. */
public final class Effects {

    private static final Vector UP = new Vector(0, 1, 0);
    private static final Particle.DustOptions GOLD = new Particle.DustOptions(Color.fromRGB(255, 200, 40), 1.4f);
    private static final Particle.DustOptions GOLD_BIG = new Particle.DustOptions(Color.fromRGB(255, 190, 30), 2.2f);
    private static final Particle.DustOptions WHITE = new Particle.DustOptions(Color.fromRGB(255, 255, 255), 1.6f);

    private Effects() {}

    /** Passive Heavenly Flight: a light golden trail while gliding. */
    public static void passiveTrail(Player p) {
        World w = p.getWorld();
        Vector d = p.getLocation().getDirection().normalize();
        Location l = p.getLocation().add(0, 0.7, 0).subtract(d.clone().multiply(0.8));
        w.spawnParticle(Particle.DUST, l, 2, 0.15, 0.15, 0.15, 0, GOLD);
        w.spawnParticle(Particle.END_ROD, l, 1, 0.1, 0.1, 0.1, 0.0);
    }

    /** Bright golden flash plus a burst of white and gold particles at activation. */
    public static void flash(Player p) {
        World w = p.getWorld();
        Location c = p.getLocation().add(0, 1.0, 0);

        // The vanilla flash particle; newer versions take a colour, so try that first.
        try {
            w.spawnParticle(Particle.FLASH, c, 1, 0, 0, 0, 0, Color.fromRGB(255, 215, 90));
        } catch (RuntimeException e) {
            try {
                w.spawnParticle(Particle.FLASH, c, 1);
            } catch (RuntimeException ignored) {
                // no flash particle available, the burst below still plays
            }
        }

        w.spawnParticle(Particle.END_ROD, c, 50, 0.5, 0.5, 0.5, 0.25);
        w.spawnParticle(Particle.DUST, c, 90, 0.7, 0.7, 0.7, 0, GOLD_BIG);
        w.spawnParticle(Particle.DUST, c, 45, 0.6, 0.6, 0.6, 0, WHITE);
        w.spawnParticle(Particle.FIREWORK, c, 30, 0.4, 0.4, 0.4, 0.1);

        // Expanding ring around the player
        for (int i = 0; i < 28; i++) {
            double a = (Math.PI * 2 * i) / 28.0;
            Vector out = new Vector(Math.cos(a), 0, Math.sin(a));
            w.spawnParticle(Particle.END_ROD, c, 0, out.getX(), 0.05, out.getZ(), 0.45);
        }

        w.playSound(c, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.2f);
        w.playSound(c, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.5f);
        w.playSound(c, Sound.ENTITY_ENDER_DRAGON_FLAP, 0.8f, 1.4f);
    }

    /** Powerful golden trail while the boost is active. */
    public static void boostTrail(Player p, Vector dir) {
        World w = p.getWorld();
        Location l = p.getLocation().add(0, 0.8, 0).subtract(dir.clone().multiply(0.9));
        w.spawnParticle(Particle.DUST, l, 8, 0.3, 0.3, 0.3, 0, GOLD_BIG);
        w.spawnParticle(Particle.DUST, l, 3, 0.25, 0.25, 0.25, 0, WHITE);
        w.spawnParticle(Particle.END_ROD, l, 3, 0.2, 0.2, 0.2, 0.02);
        w.spawnParticle(Particle.FIREWORK, l, 1, 0.1, 0.1, 0.1, 0.02);
    }

    /**
     * Draws a pair of golden wings behind the player, in the plane perpendicular to
     * the flight direction. {@code phase} animates a gentle flap.
     */
    public static void wings(Player p, Vector dir, int phase) {
        World w = p.getWorld();
        Vector d = dir.clone().normalize();

        Vector right = d.clone().crossProduct(UP);
        if (right.lengthSquared() < 1.0e-4) right = new Vector(1, 0, 0);
        right.normalize();
        Vector up = right.clone().crossProduct(d).normalize();

        Location base = p.getLocation().add(0, 1.0, 0).subtract(d.clone().multiply(0.4));
        double flap = 0.85 + 0.15 * Math.sin(phase * 0.9);

        double[] featherAt = {0.25, 0.40, 0.55, 0.70, 0.85, 1.00};

        for (int side = -1; side <= 1; side += 2) {
            // Wing bone: an upward sweeping arch
            for (int i = 0; i <= 10; i++) {
                double t = i / 10.0;
                Location pt = wingPoint(base, right, up, d, side, 0.25 + 1.6 * t, (0.15 + 1.1 * Math.sin(t * Math.PI * 0.6)) * flap, 0.3 * t);
                w.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, GOLD);
            }
            // Feathers hanging from the bone
            for (double t : featherAt) {
                double boneLat = 0.25 + 1.6 * t;
                double boneVert = (0.15 + 1.1 * Math.sin(t * Math.PI * 0.6)) * flap;
                double length = 1.1 - 0.5 * t;
                for (int s = 1; s <= 4; s++) {
                    double f = s / 4.0;
                    Location pt = wingPoint(base, right, up, d, side,
                            boneLat + 0.25 * f, boneVert - length * f, 0.3 * t + 0.15 * f);
                    if (s == 4) {
                        w.spawnParticle(Particle.END_ROD, pt, 1, 0, 0, 0, 0);
                    } else {
                        w.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, (s % 2 == 0) ? WHITE : GOLD);
                    }
                }
            }
        }
    }

    private static Location wingPoint(Location base, Vector right, Vector up, Vector d,
                                      int side, double lateral, double vertical, double back) {
        Vector off = right.clone().multiply(side * lateral)
                .add(up.clone().multiply(vertical))
                .subtract(d.clone().multiply(back));
        return base.clone().add(off);
    }
}
