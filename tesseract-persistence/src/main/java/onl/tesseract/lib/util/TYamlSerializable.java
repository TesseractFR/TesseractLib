package onl.tesseract.lib.util;

import org.bukkit.configuration.ConfigurationSection;

/**
 * A class that can be serialized/deserialized to/from a {@link ConfigurationSection}
 * <p>
 * <b>Serialization</b>
 * <p>
 * The interface defines a {@link TYamlSerializable#serialize()}. Implementations should create a new
 * ConfigurationSection, fill it with the wanted fields and return it. To save nested list of objects also annotated
 * with {@link TYamlSerializable}, {@code ConfigurationSectionUtils.setSectionList} can be used
 * <p>
 * <b>Deserialization</b>
 * <p>
 * Implementing classes should contain a <i>T deserialize(ConfigurationSection)</i> static method, taking a
 * ConfigurationSection in parameters and returning a new class instance. To load a nested list of objects also
 * annotated with {@link TYamlSerializable}, {@code ConfigurationSectionUtils.getSectionList} can be used
 */
@FunctionalInterface
public interface TYamlSerializable {

    ConfigurationSection serialize();
}
