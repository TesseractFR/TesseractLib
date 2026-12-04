package onl.tesseract.lib.persistantcontainer;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

public class NamedspacedKeyProvider {

    private final Plugin plugin;

    public NamedspacedKeyProvider(Plugin plugin) {
        this.plugin = plugin;
    }

    public NamespacedKey get(String key) {
        return new NamespacedKey(plugin, key);
    }

    public @Nullable String getString(ItemMeta meta, String key) {
        return meta.getPersistentDataContainer().get(get(key), PersistentDataType.STRING);
    }
}
