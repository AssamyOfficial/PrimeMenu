package corp.prime.menu;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class MenuHolder implements InventoryHolder {
    private final String view;

    public MenuHolder(String view) {
        this.view = view;
    }

    public String view() {
        return view;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
