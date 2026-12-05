package dev.celestialwings;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public final class CelestialWingsPlugin extends JavaPlugin {

    private NamespacedKey recipeKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        WingsItem.init(this);

        DivineBoost boost = new DivineBoost(this);
        getServer().getPluginManager().registerEvents(new WingsListener(this, boost), this);

        WingsCommand cmd = new WingsCommand(this);
        PluginCommand pc = getCommand("celestialwings");
        if (pc != null) {
            pc.setExecutor(cmd);
            pc.setTabCompleter(cmd);
        }

        registerRecipe();

        // Heavenly Flight: golden trail for everyone gliding in the Wings
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player p : getServer().getOnlinePlayers()) {
                if (p.isGliding() && WingsItem.isWings(p.getInventory().getChestplate())) {
                    Effects.passiveTrail(p);
                }
            }
        }, 20L, 2L);
    }

    @Override
    public void onDisable() {
        if (recipeKey != null) {
            getServer().removeRecipe(recipeKey);
        }
    }

    private void registerRecipe() {
        if (!getConfig().getBoolean("recipe.enabled", true)) return;

        recipeKey = new NamespacedKey(this, "celestial_wings");
        ShapedRecipe recipe = new ShapedRecipe(recipeKey,
                WingsItem.create(getConfig().getBoolean("unbreakable", true)));
        recipe.shape(" N ", "GEG", "F F");
        recipe.setIngredient('N', Material.NETHER_STAR);
        recipe.setIngredient('G', Material.GOLD_BLOCK);
        recipe.setIngredient('E', Material.ELYTRA);
        recipe.setIngredient('F', Material.FEATHER);
        getServer().addRecipe(recipe);
    }
}
