package onl.tesseract.lib.repository;

import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public abstract class YamlFolderRepository<T, ID> extends RepositoryWithCache<T, ID> {

    private final String folderPath;
    private boolean allFetched = false;

    protected YamlFolderRepository(String folderPath) {
        this.folderPath = folderPath;
    }

    public String getFolderPath() {
        return folderPath;
    }

    private Collection<T> readAll() {
        File folder = new File(folderPath);
        if (!folder.exists()) return List.of();
        File[] files = folder.listFiles(file -> file.getName().endsWith(".yml"));
        List<T> entities = files == null ? List.of() : Arrays.stream(files)
                .map(YamlConfiguration::loadConfiguration)
                .map(this::parse)
                .toList();
        entities.forEach(entity -> cache(idOf(entity), entity));
        allFetched = true;
        return entities;
    }

    public Collection<T> getAll() {
        return allFetched ? cache.values() : readAll();
    }

    @Override
    public @Nullable T read(ID id) {
        File file = new File(folderPath + "/" + id + ".yml");
        return file.exists() ? parse(YamlConfiguration.loadConfiguration(file)) : null;
    }

    @Override
    public T write(T entity) {
        File file = new File(folderPath + "/" + idOf(entity) + ".yml");
        try {
            serialize(entity).save(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Error while saving file " + file, e);
        }
        return entity;
    }

    protected File fileFor(ID id) {
        return new File(folderPath + "/" + id + ".yml");
    }

    public abstract T parse(YamlConfiguration yaml);

    public abstract YamlConfiguration serialize(T entity);
}
