package onl.tesseract.lib.persistence.yaml.equipment;

import onl.tesseract.lib.equipment.Invocable;
import onl.tesseract.lib.persistence.yaml.YamlSerializer;
import org.bukkit.configuration.ConfigurationSection;

import java.util.UUID;

public abstract class InvocableGenericSerializer<T extends Invocable> implements YamlSerializer<T> {

    public UUID parsePlayerID(ConfigurationSection config) {
        return UUID.fromString(config.getString("playerUUID"));
    }

    public boolean parseInvoked(ConfigurationSection config) {
        return config.getBoolean("invoked");
    }

    public int parseHandSlot(ConfigurationSection config) {
        return config.getInt("handSlot");
    }

    public void writeGenericProps(ConfigurationSection config, T invocable) {
        config.set("playerUUID", invocable.getPlayerUUID().toString());
        config.set("invoked", invocable.isInvoked());
        config.set("handSlot", invocable.getHandSlot());
    }
}
