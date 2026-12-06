package hostel;

import hostel.model.*;
import hostel.repo.InMemoryRepository;
import hostel.repo.Repository;
import hostel.service.*;

import java.time.LocalDate;
import java.util.List;

/** Composition root: the only place that chooses concrete classes and injects them (Dependency Injection). */
public class AppContext {
    public final Repository<Applicant> applicants = new InMemoryRepository<>();
    public final Repository<MaintenanceRequest> maintenance = new InMemoryRepository<>();
    public final Repository<VisitorEntry> visitors = new InMemoryRepository<>();
    public final List<Room> rooms = List.of(
            new Room("A101", "Single", 1, 45000), new Room("A102", "Single", 1, 45000),
            new Room("B201", "Double", 2, 30000), new Room("B202", "Double", 2, 30000),
            new Room("C301", "Triple", 3, 22000));
    public final CgpaDistanceRule eligibility = new CgpaDistanceRule();
    public final AllocationService allocation =
            new AllocationService(applicants, rooms, new MeritScoreRule(), eligibility);
    public final PaymentService payments = new PaymentService(applicants);

    public AppContext() {
        // Sample applicants so the demo starts with data to rank.
        add("Ayesha Khan", "1730112345671", "03001234567", LocalDate.of(2004, 3, 12), 3.8, 220, "Single");
        add("Bilal Ahmad", "1730198765432", "03111234567", LocalDate.of(2003, 7, 5), 3.4, 150, "Double");
        add("Hira Noor", "1730155555551", "03211234567", LocalDate.of(2004, 1, 20), 3.9, 8, "Double");
        add("Usman Ali", "1730144444441", "03451234567", LocalDate.of(2005, 5, 9), 2.6, 300, "Single");
        add("Sana Gul", "1730133333331", "03331234567", LocalDate.of(2004, 11, 30), 3.1, 90, "Triple");
        add("Zain Raza", "1730122222221", "03021234567", LocalDate.of(2003, 9, 17), 1.8, 120, "Triple");
    }

    private void add(String name, String cnic, String phone, LocalDate dob, double cgpa, double km, String pref) {
        String first = name.split(" ")[0].toLowerCase();
        applicants.create(new Applicant(name, cnic, first + "@mail.com", phone, dob, cgpa, km, pref, first + "_transcript.pdf"));
    }
}
