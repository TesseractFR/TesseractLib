package onl.tesseract.lib.persistence.yaml;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;
import org.joml.ConfigurationException;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

public interface YamlSerializer<T> {

    YamlConfiguration serialize(T value);

    T deserialize(ConfigurationSection yaml);

    default void saveToFile(T value, File file) {
        try {
            serialize(value).save(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Error while saving file " + file, e);
        }
    }

    default @Nullable T loadFromFile(File file) {
        if (!file.exists()) return null;
        try {
            return deserialize(YamlConfiguration.loadConfiguration(file));
        } catch (Exception e) {
            throw new ConfigurationException("Error while loading file " + file, e);
        }
    }
}
