package hostel.repo;

import hostel.model.Identifiable;

/** Full create / read / update / delete contract, for the screens and services that modify data. */
public interface Repository<T extends Identifiable> extends ReadOnlyRepository<T> {
    T create(T item);
    void update(T item);
    boolean delete(int id);
}
