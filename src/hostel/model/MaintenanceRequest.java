package hostel.model;

import java.time.LocalDate;

/** A problem reported by a resident (plumbing, electrical, ...) and tracked until resolved. */
public class MaintenanceRequest implements Identifiable {
    public enum Status { OPEN, IN_PROGRESS, RESOLVED }

    private int id;
    private final String roomNo;
    private final LocalDate reportedOn;
    private String category, description;
    private Status status = Status.OPEN;

    public MaintenanceRequest(String roomNo, String category, String description) {
        this.roomNo = roomNo; this.category = category; this.description = description;
        this.reportedOn = LocalDate.now();
    }

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public String getRoomNo() { return roomNo; }
    public LocalDate getReportedOn() { return reportedOn; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public Status getStatus() { return status; }

    public void edit(String category, String description, Status status) {
        this.category = category; this.description = description; this.status = status;
    }
}
