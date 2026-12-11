package corp.prime.menu;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class MenuHolder implements InventoryHolder {
    private final String view;
    private final int page;

    public MenuHolder(String view) {
        this(view, 0);
    }

    public MenuHolder(String view, int page) {
        this.view = view;
        this.page = Math.max(0, page);
    }

    public String view() { return view; }
    public int page() { return page; }

    @Override
    public Inventory getInventory() { return null; }
}
