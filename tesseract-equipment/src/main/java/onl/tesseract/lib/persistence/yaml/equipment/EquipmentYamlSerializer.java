package onl.tesseract.lib.persistence.yaml.equipment;

import onl.tesseract.lib.equipment.Equipment;
import onl.tesseract.lib.equipment.Invocable;
import onl.tesseract.lib.persistence.yaml.YamlSerializer;
import onl.tesseract.lib.serialization.ConfigurationSectionUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class EquipmentYamlSerializer implements YamlSerializer<Equipment> {

    public static final EquipmentYamlSerializer INSTANCE = new EquipmentYamlSerializer();

    private EquipmentYamlSerializer() {
    }

    @Override
    public Equipment deserialize(ConfigurationSection yaml) {
        UUID uuid = UUID.fromString(yaml.getString("playerUUID"));
        List<Invocable> invocables = ConfigurationSectionUtils.getSectionList(
                yaml, "invocables", InvocableYamlSerializer.INSTANCE::deserialize);
        return new Equipment(uuid, new ArrayList<>(invocables));
    }

    @Override
    public YamlConfiguration serialize(Equipment value) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("playerUUID", value.getPlayerUUID().toString());
        ConfigurationSectionUtils.setSectionList(
                yaml, "invocables", value.getInvocables(), InvocableYamlSerializer.INSTANCE::serialize);
        return yaml;
    }
}
