package corp.prime.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.List;

public final class MenuListener implements Listener {
    private final PrimeMenuPlugin plugin;
    public MenuListener(PrimeMenuPlugin plugin) { this.plugin = plugin; }

    public void openMain(Player player) {
        Inventory inv = Bukkit.createInventory(new MenuHolder("main"), 27, Component.text("PRIME • MENU"));
        inv.setItem(11, item(Material.WHITE_BED, "§bМои дома", "§7Открыть список домов"));
        inv.setItem(15, item(Material.ENDER_EYE, "§bВарпы сервера", "§7Открыть список варпов"));
        inv.setItem(22, plugin.navigation().isAvailable()
                ? item(Material.NETHER_STAR, "§aНавигация подключена", "§7Действия выполняет NAVI")
                : item(Material.BARRIER, "§cНавигация недоступна", "§7Нужен PrimeAPI и NAVI"));
        player.openInventory(inv);
    }

    private ItemStack item(Material material, String name, String lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacySection().deserialize(name));
        meta.lore(List.of(LegacyComponentSerializer.legacySection().deserialize(lore)));
        stack.setItemMeta(meta);
        return stack;
    }

    private void openEntries(Player player, String type) {
        List<String> names = plugin.navigation().entries(player, type);
        Inventory inv = Bukkit.createInventory(new MenuHolder(type.toLowerCase()), 54,
                Component.text(type.equals("HOME") ? "PRIME • ДОМА" : "PRIME • ВАРПЫ"));
        Material icon = type.equals("HOME") ? Material.WHITE_BED : Material.ENDER_PEARL;
        int slot = 0;
        for (String name : names) {
            if (slot >= 45) break;
            inv.setItem(slot++, item(icon, "§b" + name, "§7Нажмите для перемещения"));
        }
        if (names.isEmpty()) inv.setItem(22, item(Material.BARRIER, "§cСписок пуст", "§7Нет доступных записей"));
        inv.setItem(49, item(Material.ARROW, "§eНазад", "§7Главное меню"));
        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= event.getView().getTopInventory().getSize()) return;
        if (holder.view().equals("main")) {
            if (slot == 11) openEntries(player, "HOME");
            if (slot == 15) openEntries(player, "WARP");
            return;
        }
        if (slot == 49) { openMain(player); return; }
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta() || clicked.getItemMeta().displayName() == null) return;
        String name = PlainTextComponentSerializer.plainText().serialize(clicked.getItemMeta().displayName())
                .replaceFirst("^§[0-9a-fk-or]", "").trim();
        if (name.isBlank() || name.equals("Список пуст") || name.equals("Назад")) return;
        String action = holder.view().equals("home") ? "TELEPORT_HOME" : "TELEPORT_WARP";
        NavigationServiceBridge.Result result = plugin.navigation().execute(player, action, name);
        player.sendMessage(result.success() ? Component.text("Навигация выполнена.")
                : Component.text("Навигация: " + result.message()));
        if (result.success() && plugin.getConfig().getBoolean("menus.close-on-action", true)) player.closeInventory();
    }
}