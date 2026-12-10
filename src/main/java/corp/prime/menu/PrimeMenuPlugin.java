package corp.prime.menu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class PrimeMenuPlugin extends JavaPlugin {
    private NavigationServiceBridge navigation;
    private MenuListener menuListener;

    @Override public void onEnable() {
        saveDefaultConfig();
        navigation = new NavigationServiceBridge(this);
        menuListener = new MenuListener(this);
        getServer().getPluginManager().registerEvents(menuListener, this);
        getCommand("menu").setExecutor(this);
        getCommand("menu").setTabCompleter(this);
        getLogger().info("PrimeMenu enabled. Optional PrimeAPI navigation bridge initialized.");
    }
    @Override public void onDisable() { getLogger().info("PrimeMenu disabled."); }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) { sender.sendMessage("Эту команду может выполнить только игрок."); return true; }
        if (!player.hasPermission("primemenu.open")) { player.sendMessage("§cНедостаточно прав."); return true; }
        menuListener.openMain(player);
        return true;
    }
    public NavigationServiceBridge navigation() { return navigation; }
}