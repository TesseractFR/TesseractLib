package onl.tesseract.lib.persistence.yaml.equipment;

import onl.tesseract.lib.equipment.Invocable;
import onl.tesseract.lib.persistence.yaml.YamlSerializer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class InvocableYamlSerializer implements YamlSerializer<Invocable> {

    public static final InvocableYamlSerializer INSTANCE = new InvocableYamlSerializer();

    private final Map<String, YamlSerializer<?>> typeSerializers = new HashMap<>();

    private InvocableYamlSerializer() {
    }

    public <T extends Invocable> void registerTypeSerializer(String type, YamlSerializer<T> serializer) {
        typeSerializers.put(type, serializer);
    }

    @Override
    public Invocable deserialize(ConfigurationSection yaml) {
        String type = yaml.getString("type");
        YamlSerializer<Invocable> typeSerializer = serializerFor(type);
        return typeSerializer.deserialize(Objects.requireNonNull(yaml.getConfigurationSection("data")));
    }

    @Override
    public YamlConfiguration serialize(Invocable value) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("type", value.getUniqueName());
        YamlSerializer<Invocable> typeSerializer = serializerFor(value.getUniqueName());
        yaml.set("data", typeSerializer.serialize(value));
        return yaml;
    }

    @SuppressWarnings("unchecked")
    private YamlSerializer<Invocable> serializerFor(String type) {
        YamlSerializer<?> serializer = typeSerializers.get(type);
        if (serializer == null) throw new IllegalStateException("No type serializer for " + type);
        return (YamlSerializer<Invocable>) serializer;
    }
}
