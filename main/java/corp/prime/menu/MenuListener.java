package corp.prime.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class MenuListener implements Listener {
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();
    private final PrimeMenuPlugin plugin;

    public MenuListener(PrimeMenuPlugin plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        openMenu(player, "main");
    }

    public void openMenu(Player player, String menuId) {
        String base = "menus." + menuId;
        if (!plugin.getConfig().isConfigurationSection(base)) {
            player.sendMessage(color(plugin.getConfig().getString("messages.menu-not-found", "&cМеню не найдено.")));
            return;
        }

        int size = plugin.getConfig().getInt(base + ".size", 27);
        if (size < 9 || size > 54 || size % 9 != 0) size = 27;
        String title = plugin.getConfig().getString(base + ".title", "&bPRIME &8• &fMENU");
        Inventory inventory = Bukkit.createInventory(new MenuHolder(menuId), size, color(title));

        var items = plugin.getConfig().getConfigurationSection(base + ".items");
        if (items != null) {
            for (String key : items.getKeys(false)) {
                String path = base + ".items." + key;
                int slot = plugin.getConfig().getInt(path + ".slot", -1);
                if (slot < 0 || slot >= size) {
                    plugin.getLogger().warning("Invalid slot for menu item " + menuId + "." + key);
                    continue;
                }
                inventory.setItem(slot, createItem(path));
            }
        }
        fillEmptySlots(inventory);
        player.openInventory(inventory);
    }

    private void fillEmptySlots(Inventory inventory) {
        if (!plugin.getConfig().getBoolean("menus.fillers.enabled", true)) return;
        String materialName = plugin.getConfig().getString("menus.fillers.material", "BLACK_STAINED_GLASS_PANE");
        Material material = Material.matchMaterial(materialName == null ? "BLACK_STAINED_GLASS_PANE" : materialName);
        if (material == null || !material.isItem()) material = Material.BLACK_STAINED_GLASS_PANE;
        ItemStack filler = simpleItem(material,
                plugin.getConfig().getString("menus.fillers.name", " "),
                plugin.getConfig().getStringList("menus.fillers.lore"));
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (inventory.getItem(slot) == null) inventory.setItem(slot, filler.clone());
        }
    }

    private ItemStack createItem(String path) {
        String materialName = plugin.getConfig().getString(path + ".material", "PAPER");
        Material material = Material.matchMaterial(materialName == null ? "PAPER" : materialName);
        if (material == null || !material.isItem()) material = Material.PAPER;

        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(color(plugin.getConfig().getString(path + ".name", "&fUnnamed item")));
        List<Component> lore = new ArrayList<>();
        for (String line : plugin.getConfig().getStringList(path + ".lore")) lore.add(color(line));
        if (!lore.isEmpty()) meta.lore(lore);
        stack.setItemMeta(meta);
        return stack;
    }

    private Component color(String input) {
        return LEGACY.deserialize(org.bukkit.ChatColor.translateAlternateColorCodes('&', input == null ? "" : input));
    }

    private void openNavigationEntries(Player player, String type) {
        openNavigationEntries(player, type, 0);
    }

    private void openNavigationEntries(Player player, String type, int requestedPage) {
        if (!plugin.navigation().isAvailable()) {
            player.sendMessage(color(plugin.getConfig().getString("messages.navigation-unavailable",
                    "&cНавигация недоступна. Проверьте PrimeAPI и NAVI.")));
            return;
        }

        List<String> names = plugin.navigation().entries(player, type);
        String menuId = type.equals("HOME") ? "homes" : "warps";
        String base = "menus." + menuId;
        int size = plugin.getConfig().getInt(base + ".size", 54);
        if (size < 9 || size > 54 || size % 9 != 0) size = 54;
        String defaultTitle = type.equals("HOME") ? "&bPRIME &8• &fДОМА" : "&bPRIME &8• &fВАРПЫ";
        int pageSize = Math.max(1, size - 9);
        int pageCount = Math.max(1, (int) Math.ceil(names.size() / (double) pageSize));
        int page = Math.max(0, Math.min(requestedPage, pageCount - 1));
        Inventory inventory = Bukkit.createInventory(new MenuHolder(menuId, page),
                size, color(plugin.getConfig().getString(base + ".title", defaultTitle)));

        Material icon = Material.matchMaterial(plugin.getConfig().getString(base + ".item.material",
                type.equals("HOME") ? "WHITE_BED" : "ENDER_PEARL"));
        if (icon == null || !icon.isItem()) icon = Material.PAPER;
        String nameFormat = plugin.getConfig().getString(base + ".item.name", "&b{name}");
        List<String> loreFormat = plugin.getConfig().getStringList(base + ".item.lore");
        int startIndex = page * pageSize;
        int endIndex = Math.min(names.size(), startIndex + pageSize);
        for (int i = startIndex; i < endIndex; i++) {
            String destination = names.get(i);
            ItemStack stack = new ItemStack(icon);
            ItemMeta meta = stack.getItemMeta();
            meta.displayName(color(nameFormat.replace("{name}", destination)));
            List<Component> lore = new ArrayList<>();
            for (String line : loreFormat) lore.add(color(line.replace("{name}", destination)));
            if (!lore.isEmpty()) meta.lore(lore);
            stack.setItemMeta(meta);
            inventory.setItem(i - startIndex, stack);
        }
        if (names.isEmpty()) {
            inventory.setItem(size / 2, simpleItem(Material.BARRIER,
                    plugin.getConfig().getString("menus.empty.name", "&cСписок пуст"),
                    plugin.getConfig().getStringList("menus.empty.lore")));
        }
        fillEmptySlots(inventory);
        if (pageCount > 1) {
            inventory.setItem(size - 9, simpleItem(Material.ARROW,
                    plugin.getConfig().getString("menus.pagination.previous.name", "&e← Предыдущая страница"),
                    plugin.getConfig().getStringList("menus.pagination.previous.lore")));
            inventory.setItem(size - 1, simpleItem(Material.ARROW,
                    plugin.getConfig().getString("menus.pagination.next.name", "&eСледующая страница →"),
                    plugin.getConfig().getStringList("menus.pagination.next.lore")));
        }
        inventory.setItem(size - 5, simpleItem(Material.ARROW,
                plugin.getConfig().getString("menus.back.name", "&eНазад"),
                plugin.getConfig().getStringList("menus.back.lore")));
        inventory.setItem(size - 4, simpleItem(Material.PAPER,
                plugin.getConfig().getString("menus.pagination.indicator", "&bСтраница &f{page}&7/&f{pages}")
                        .replace("{page}", String.valueOf(page + 1))
                        .replace("{pages}", String.valueOf(pageCount)), List.of()));
        player.openInventory(inventory);
    }

    private ItemStack simpleItem(Material material, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(color(name));
        List<Component> lore = new ArrayList<>();
        for (String line : loreLines) lore.add(color(line));
        if (!lore.isEmpty()) meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        int rawSlot = event.getRawSlot();
        Inventory top = event.getView().getTopInventory();
        if (rawSlot < 0 || rawSlot >= top.getSize()) return;

        String menuId = holder.view();
        if (menuId.equals("homes") || menuId.equals("warps")) {
            if (rawSlot == top.getSize() - 9 && holder.page() > 0) {
                openNavigationEntries(player, menuId.equals("homes") ? "HOME" : "WARP", holder.page() - 1);
                return;
            }
            if (rawSlot == top.getSize() - 1) {
                openNavigationEntries(player, menuId.equals("homes") ? "HOME" : "WARP", holder.page() + 1);
                return;
            }
            if (rawSlot == top.getSize() - 5) {
                openMain(player);
                return;
            }
            if (rawSlot >= top.getSize() - 9) return;
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta() || clicked.getItemMeta().displayName() == null) return;
            String destination = PlainTextComponentSerializer.plainText()
                    .serialize(clicked.getItemMeta().displayName()).trim();
            if (destination.isBlank()) return;
            String action = menuId.equals("homes") ? "TELEPORT_HOME" : "TELEPORT_WARP";
            NavigationServiceBridge.Result result = plugin.navigation().execute(player, action, destination);
            player.sendMessage(color(result.success()
                    ? plugin.getConfig().getString("messages.teleport-success", "&aТелепортация выполнена.")
                    : plugin.getConfig().getString("messages.action-failed", "&cНе удалось выполнить действие: &f{message}")
                            .replace("{message}", result.message())));
            if (result.success() && plugin.getConfig().getBoolean("menus.close-on-action", true)) player.closeInventory();
            return;
        }

        String itemKey = findItemKey(menuId, rawSlot);
        if (itemKey == null) return;
        String path = "menus." + menuId + ".items." + itemKey;
        String action = plugin.getConfig().getString(path + ".action", "none").toLowerCase();
        String target = plugin.getConfig().getString(path + ".target", "");
        switch (action) {
            case "open_menu" -> openMenu(player, target);
            case "homes" -> openNavigationEntries(player, "HOME");
            case "warps" -> openNavigationEntries(player, "WARP");
            case "close" -> player.closeInventory();
            case "player_command" -> {
                if (!target.isBlank()) {
                    player.closeInventory();
                    player.performCommand(target.replace("{player}", player.getName()));
                }
            }
            case "console_command" -> {
                if (!target.isBlank()) {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), target.replace("{player}", player.getName()));
                    if (plugin.getConfig().getBoolean("menus.close-on-action", true)) player.closeInventory();
                }
            }
            default -> { }
        }
    }

    private String findItemKey(String menuId, int slot) {
        String path = "menus." + menuId + ".items";
        var section = plugin.getConfig().getConfigurationSection(path);
        if (section == null) return null;
        for (String key : section.getKeys(false)) {
            if (plugin.getConfig().getInt(path + "." + key + ".slot", -1) == slot) return key;
        }
        return null;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuHolder) event.setCancelled(true);
    }
}
