package onl.tesseract.lib.repository;

import org.jetbrains.annotations.Nullable;

public interface ReadRepository<T, ID> {

    /**
     * Find an entity by its id
     *
     * @return The entity mapped to this id, null if not found
     */
    @Nullable T getById(ID id);

    /**
     * @return The ID mapped to this entity
     */
    ID idOf(T entity);
}
