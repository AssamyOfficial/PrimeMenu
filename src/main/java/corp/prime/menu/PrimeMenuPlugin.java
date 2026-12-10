package corp.prime.menu;

import org.bukkit.plugin.java.JavaPlugin;

/** Main lifecycle entry point for PrimeMenu. */
public final class PrimeMenuPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("PrimeMenu enabled. GUI engine foundation initialized.");
    }

    @Override
    public void onDisable() {
        getLogger().info("PrimeMenu disabled.");
    }
}
