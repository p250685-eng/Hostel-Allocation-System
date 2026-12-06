package hostel.model;

/** Anything stored in a repository has an integer id that the repository assigns. */
public interface Identifiable {
    int getId();
    void setId(int id);
}
