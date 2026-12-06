package hostel.model;

import java.time.LocalDate;

/** The main entity: a student's hostel application together with the outcome of the allocation. */
public class Applicant implements Identifiable {
    public enum Status { PENDING, ALLOCATED, WAITLISTED, REJECTED }

    private int id;
    private final String name, cnic, email, phone, roomPreference, documentName;
    private final LocalDate dateOfBirth;
    private final double cgpa, distanceKm;
    private Status status = Status.PENDING;
    private String roomNo = "-";
    private String remark = "";
    private double duesTotal, duesPaid;

    public Applicant(String name, String cnic, String email, String phone, LocalDate dateOfBirth,
                     double cgpa, double distanceKm, String roomPreference, String documentName) {
        this.name = name; this.cnic = cnic; this.email = email; this.phone = phone;
        this.dateOfBirth = dateOfBirth; this.cgpa = cgpa; this.distanceKm = distanceKm;
        this.roomPreference = roomPreference; this.documentName = documentName;
    }

    /** Used when the warden edits an application: the edited copy keeps the allocation result and dues. */
    public void copyAllocationStateFrom(Applicant other) {
        this.status = other.status; this.roomNo = other.roomNo; this.remark = other.remark;
        this.duesTotal = other.duesTotal; this.duesPaid = other.duesPaid;
    }

    public double getOutstandingDues() { return duesTotal - duesPaid; }

    public void allocate(Room room) {
        status = Status.ALLOCATED;
        roomNo = room.getRoomNo();
        remark = "Allotted";
        duesTotal = room.getSemesterFee();
    }

    public void markWaitlisted(String reason) { status = Status.WAITLISTED; remark = reason; }
    public void markRejected(String reason) { status = Status.REJECTED; remark = reason; }
    public void addPayment(double amount) { duesPaid += amount; }

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public String getCnic() { return cnic; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public double getCgpa() { return cgpa; }
    public double getDistanceKm() { return distanceKm; }
    public String getRoomPreference() { return roomPreference; }
    public String getDocumentName() { return documentName; }
    public Status getStatus() { return status; }
    public String getRoomNo() { return roomNo; }
    public String getRemark() { return remark; }
    public double getDuesTotal() { return duesTotal; }
    public double getDuesPaid() { return duesPaid; }

    @Override public String toString() { return "#" + id + " " + name + " (" + roomNo + ")"; }
}
