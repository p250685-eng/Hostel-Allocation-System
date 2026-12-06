package hostel.repo;

import java.util.List;
import java.util.Optional;

/** ISP: screens that only display data (reports, lookups) depend on this, so they cannot change anything. */
public interface ReadOnlyRepository<T> {
    Optional<T> findById(int id);
    List<T> findAll();
}
