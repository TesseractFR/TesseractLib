package onl.tesseract.lib.repository;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Repository with cache on read and writes
 */
public abstract class RepositoryWithCache<T, ID> implements Repository<T, ID> {

    protected final Map<ID, T> cache = new HashMap<>();

    @Override
    public final @Nullable T getById(ID id) {
        T cached = cache.get(id);
        return cached != null ? cached : cache(id, read(id));
    }

    @Override
    public T save(T entity) {
        T saved = write(entity);
        cache(idOf(entity), entity);
        return saved;
    }

    public abstract @Nullable T read(ID id);

    public abstract T write(T entity);

    protected Map<ID, T> getCache() {
        return cache;
    }

    @Contract(pure = true, value = "_, null -> null; _, !null -> !null")
    protected @Nullable T cache(ID id, @Nullable T t) {
        if (t != null)
            cache.put(id, t);
        else
            cache.remove(id);
        return t;
    }

    public void evict(ID id) {
        cache.remove(id);
    }

    public void evictAll() {
        cache.clear();
    }
}
