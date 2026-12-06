package hostel.repo;

import hostel.model.Identifiable;

import java.util.*;

/** Keeps data in memory (resets on restart). Methods are synchronized so many users can work at once. */
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {
    private final Map<Integer, T> items = new LinkedHashMap<>();
    private int nextId = 1;

    @Override public synchronized T create(T item) {
        item.setId(nextId++);
        items.put(item.getId(), item);
        return item;
    }

    @Override public synchronized Optional<T> findById(int id) { return Optional.ofNullable(items.get(id)); }

    @Override public synchronized List<T> findAll() { return new ArrayList<>(items.values()); }

    @Override public synchronized void update(T item) {
        if (!items.containsKey(item.getId())) throw new NoSuchElementException("Record " + item.getId() + " does not exist");
        items.put(item.getId(), item);
    }

    @Override public synchronized boolean delete(int id) { return items.remove(id) != null; }
}
