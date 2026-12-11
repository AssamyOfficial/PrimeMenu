package corp.prime.menu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public final class PrimeMenuPlugin extends JavaPlugin {
    private NavigationServiceBridge navigation;
    private MenuListener menuListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        navigation = new NavigationServiceBridge(this);
        menuListener = new MenuListener(this);
        getServer().getPluginManager().registerEvents(menuListener, this);
        if (getCommand("menu") != null) {
            getCommand("menu").setExecutor(this);
            getCommand("menu").setTabCompleter(this);
        }
        getLogger().info("PrimeMenu 1.2.0 enabled. Configurable GUI engine initialized.");
    }

    @Override
    public void onDisable() {
        getLogger().info("PrimeMenu disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("primemenu.admin")) {
                sender.sendMessage("§cНедостаточно прав.");
                return true;
            }
            reloadConfig();
            sender.sendMessage("§aКонфигурация PrimeMenu перезагружена.");
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может выполнить только игрок.");
            return true;
        }
        if (!player.hasPermission("primemenu.open")) {
            player.sendMessage("§cНедостаточно прав.");
            return true;
        }
        menuListener.openMain(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("primemenu.admin")) {
            String input = args[0].toLowerCase();
            return "reload".startsWith(input) ? List.of("reload") : List.of();
        }
        return new ArrayList<>();
    }

    public NavigationServiceBridge navigation() {
        return navigation;
    }
}
