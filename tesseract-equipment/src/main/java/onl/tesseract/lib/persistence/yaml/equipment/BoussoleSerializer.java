package onl.tesseract.lib.persistence.yaml.equipment;

import onl.tesseract.lib.event.equipment.invocable.Boussole;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public class BoussoleSerializer extends InvocableGenericSerializer<Boussole> {

    @Override
    public Boussole deserialize(ConfigurationSection yaml) {
        return new Boussole(parsePlayerID(yaml), parseInvoked(yaml), parseHandSlot(yaml));
    }

    @Override
    public YamlConfiguration serialize(Boussole value) {
        YamlConfiguration yamlConfiguration = new YamlConfiguration();
        writeGenericProps(yamlConfiguration, value);
        return yamlConfiguration;
    }
}
