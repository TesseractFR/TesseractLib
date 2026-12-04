package onl.tesseract.lib.repository;

import org.jetbrains.annotations.Nullable;

public interface RepositoryCK<T, IDA, IDB> extends Repository<T, RepositoryCK.CompositeKey<IDA, IDB>> {

    @Nullable T getById(IDA ida, IDB idb);

    @Override
    default @Nullable T getById(CompositeKey<IDA, IDB> id) {
        return getById(id.keyA(), id.keyB());
    }

    record CompositeKey<IDA, IDB>(IDA keyA, IDB keyB) {

        /** @deprecated use {@link #keyA()} */
        @Deprecated
        public IDA getKeyA() {
            return keyA;
        }

        /** @deprecated use {@link #keyB()} */
        @Deprecated
        public IDB getKeyB() {
            return keyB;
        }
    }
}
