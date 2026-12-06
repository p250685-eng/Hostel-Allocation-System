package hostel.model;

import java.time.LocalDateTime;
import java.time.LocalTime;

/** One visitor logged by the guard. Entries between 22:00 and 06:00 are flagged as late. */
public class VisitorEntry implements Identifiable {
    private static final LocalTime CURFEW_START = LocalTime.of(22, 0);
    private static final LocalTime CURFEW_END = LocalTime.of(6, 0);

    private int id;
    private final String visitorName, visitorPhone, purpose;
    private final int residentId;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;

    public VisitorEntry(String visitorName, String visitorPhone, int residentId, String purpose, LocalDateTime entryTime) {
        this.visitorName = visitorName; this.visitorPhone = visitorPhone;
        this.residentId = residentId; this.purpose = purpose; this.entryTime = entryTime;
    }

    public boolean isLateEntry() {
        LocalTime t = entryTime.toLocalTime();
        return !t.isBefore(CURFEW_START) || t.isBefore(CURFEW_END);
    }

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public String getVisitorName() { return visitorName; }
    public String getVisitorPhone() { return visitorPhone; }
    public int getResidentId() { return residentId; }
    public String getPurpose() { return purpose; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExitTime() { return exitTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }
}
