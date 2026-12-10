package corp.prime.menu;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class NavigationServiceBridge {
    private static final String SERVICE = "corp.prime.api.navigation.NavigationService";
    private final PrimeMenuPlugin plugin;
    public NavigationServiceBridge(PrimeMenuPlugin plugin) { this.plugin = plugin; }

    private ClassLoader loader() throws ClassNotFoundException {
        var api = Bukkit.getPluginManager().getPlugin("PrimeAPI");
        return api == null || !api.isEnabled() ? null : api.getClass().getClassLoader();
    }

    private Object provider(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> contract = Class.forName(SERVICE, true, loader);
        @SuppressWarnings({"rawtypes", "unchecked"})
        RegisteredServiceProvider<?> registration = Bukkit.getServicesManager().getRegistration((Class) contract);
        return registration == null ? null : registration.getProvider();
    }

    public boolean isAvailable() {
        try { ClassLoader l = loader(); return l != null && provider(l) != null; }
        catch (ReflectiveOperationException | LinkageError e) { return false; }
    }

    public List<String> entries(Player player, String typeName) {
        try {
            ClassLoader l = loader();
            if (l == null) return List.of();
            Object p = provider(l);
            if (p == null) return List.of();
            Class<?> contract = Class.forName(SERVICE, true, l);
            Class<?> typeClass = Class.forName("corp.prime.api.navigation.NavigationEntryType", true, l);
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object type = Enum.valueOf((Class<? extends Enum>) typeClass, typeName);
            Object result = contract.getMethod("getEntries", Player.class, typeClass).invoke(p, player, type);
            if (!(result instanceof Iterable<?> iterable)) return List.of();
            List<String> names = new ArrayList<>();
            for (Object entry : iterable) {
                Object name = entry.getClass().getMethod("name").invoke(entry);
                if (name instanceof String s && !s.isBlank()) names.add(s);
            }
            return List.copyOf(names);
        } catch (ReflectiveOperationException | LinkageError | IllegalArgumentException e) {
            plugin.getLogger().warning("PrimeAPI entries lookup failed: " + e.getMessage());
            return List.of();
        }
    }

    public Result execute(Player player, String actionName, String argument) {
        try {
            ClassLoader l = loader();
            if (l == null) return new Result("PROVIDER_UNAVAILABLE", "PrimeAPI is not loaded.");
            Object p = provider(l);
            if (p == null) return new Result("PROVIDER_UNAVAILABLE", "Navigation provider is not registered.");
            Class<?> contract = Class.forName(SERVICE, true, l);
            Class<?> actionClass = Class.forName("corp.prime.api.navigation.NavigationAction", true, l);
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object action = Enum.valueOf((Class<? extends Enum>) actionClass, actionName);
            Object response = contract.getMethod("execute", Player.class, actionClass, String.class, Player.class)
                    .invoke(p, player, action, argument, null);
            if (response == null) return new Result("INTERNAL_ERROR", "Empty navigation response.");
            Object status = response.getClass().getMethod("status").invoke(response);
            Object message = response.getClass().getMethod("messageKey").invoke(response);
            return new Result(String.valueOf(status), String.valueOf(message));
        } catch (ReflectiveOperationException | LinkageError | IllegalArgumentException e) {
            plugin.getLogger().warning("PrimeAPI navigation action failed: " + e.getMessage());
            return new Result("INTERNAL_ERROR", "Navigation action failed. Check the server log.");
        }
    }

    public record Result(String status, String message) {
        public boolean success() { return "SUCCESS".equals(status); }
    }
}