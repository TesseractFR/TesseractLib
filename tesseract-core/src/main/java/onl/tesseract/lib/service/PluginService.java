package onl.tesseract.lib.service;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;

public class PluginService {

    private final Plugin plugin;

    public PluginService(Plugin plugin) {
        this.plugin = plugin;
    }

    public Plugin getPlugin() {
        return plugin;
    }

    public void registerEventListener(Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }

    public void unregisterEventListener(Listener listener) {
        HandlerList.unregisterAll(listener);
    }

    public Inventory createInventory(int size, Component title) {
        return Bukkit.createInventory(null, size, title);
    }

    public Inventory createInventory(InventoryType type, Component title) {
        return Bukkit.createInventory(null, type, title);
    }
}
