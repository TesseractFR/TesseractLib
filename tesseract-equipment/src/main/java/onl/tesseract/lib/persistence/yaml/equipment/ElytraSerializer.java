package onl.tesseract.lib.persistence.yaml.equipment;

import onl.tesseract.lib.event.equipment.invocable.Elytra;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.UUID;

public class ElytraSerializer extends InvocableGenericSerializer<Elytra> {

    @Override
    public YamlConfiguration serialize(Elytra value) {
        YamlConfiguration yaml = new YamlConfiguration();
        writeGenericProps(yaml, value);
        yaml.set("autoGlide", value.getAutoGlide());
        yaml.set("speedLevel", value.getSpeedLevel());
        yaml.set("protectionLevel", value.getProtectionLevel());
        yaml.set("boostChargeLevel", value.getBoostChargeLevel());
        yaml.set("recoveryLevel", value.getRecoveryLevel());
        yaml.set("currentCharges", value.getCurrentCharges());
        yaml.set("rechargeProgress", value.getRechargeProgress());
        return yaml;
    }

    @Override
    public Elytra deserialize(ConfigurationSection yaml) {
        UUID uuid = parsePlayerID(yaml);
        boolean invoked = parseInvoked(yaml);
        int handSlot = parseHandSlot(yaml);
        Elytra elytra = new Elytra(uuid, invoked, handSlot);
        elytra.setAutoGlide(yaml.getBoolean("autoGlide", true));
        elytra.setSpeedLevel(yaml.getInt("speedLevel", 0));
        elytra.setProtectionLevel(yaml.getInt("protectionLevel", 0));
        elytra.setBoostChargeLevel(yaml.getInt("boostChargeLevel", 0));
        elytra.setRecoveryLevel(yaml.getInt("recoveryLevel", 0));
        elytra.setCurrentCharges(yaml.getInt("currentCharges", 0));
        elytra.setRechargeProgress(yaml.getDouble("rechargeProgress", 0.0));
        return elytra;
    }
}
