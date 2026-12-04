package onl.tesseract.lib.repository;

/**
 * Abstract persistence layer to read and write entities from a data store
 */
public interface Repository<T, ID> extends ReadRepository<T, ID> {

    /**
     * Persist the entity
     */
    T save(T entity);
}
