package onl.tesseract.lib.serialization;

import onl.tesseract.lib.util.TYamlSerializable;
import org.bukkit.configuration.ConfigurationSection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public final class ConfigurationSectionUtils {

    private static final Logger logger = LoggerFactory.getLogger(ConfigurationSectionUtils.class);

    private ConfigurationSectionUtils() {
    }

    /**
     * Save a list of complex objects. Use {@link #getSectionList(ConfigurationSection, String, Class)} to deserialize.
     *
     * @param <T> Type of the objects to save
     */
    public static <T extends TYamlSerializable> void setSectionList(ConfigurationSection config, String name,
                                                                    List<T> sectionList) {
        for (int i = 0; i < sectionList.size(); i++) {
            config.set(name + "." + i, sectionList.get(i).serialize());
        }
    }

    public static <E> void setSectionList(ConfigurationSection config, String path, Collection<E> elements,
                                          Function<? super E, ? extends ConfigurationSection> serializer) {
        int index = 0;
        for (E element : elements) {
            config.set(path + "." + index++, serializer.apply(element));
        }
    }

    public static <E> List<E> getSectionList(ConfigurationSection config, String path,
                                             Function<? super ConfigurationSection, ? extends E> parser) {
        ConfigurationSection listSection = config.getConfigurationSection(path);
        if (listSection == null) return List.of();

        return listSection.getKeys(false).stream()
                .map(listSection::getConfigurationSection)
                .filter(Objects::nonNull)
                .<E>map(parser)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Loads a list of complex objects that have been saved using
     * {@link #setSectionList(ConfigurationSection, String, List)}
     */
    public static <T extends TYamlSerializable> List<T> getSectionList(ConfigurationSection config, String name,
                                                                       Class<T> clazz) {
        ConfigurationSection listSection = config.getConfigurationSection(name);
        if (listSection == null) return List.of();

        Method deserializeMethod;
        try {
            deserializeMethod = clazz.getDeclaredMethod("deserialize", ConfigurationSection.class);
        } catch (NoSuchMethodException e) {
            logger.error("No deserialize() method for class {}", clazz.getName());
            return List.of();
        }

        List<T> resultList = new ArrayList<>();
        for (String key : listSection.getKeys(false)) {
            ConfigurationSection elementSection = listSection.getConfigurationSection(key);
            if (elementSection == null) continue;

            Object obj;
            try {
                obj = deserializeMethod.invoke(null, elementSection);
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new IllegalStateException("Failed to invoke deserialize() on class " + clazz.getName(), e);
            }
            if (!clazz.isInstance(obj)) {
                logger.error("Wrong return type for deserialize() method for class {}", clazz.getName());
                return List.of();
            }
            resultList.add(clazz.cast(obj));
        }
        return resultList;
    }
}
