package hostel.model;

import java.util.ArrayList;
import java.util.List;

/** A hostel room with a type (Single/Double/Triple), a number of beds and a semester fee. */
public class Room {
    private final String roomNo;
    private final String type;
    private final int capacity;
    private final double semesterFee;
    private final List<Integer> residentIds = new ArrayList<>();

    public Room(String roomNo, String type, int capacity, double semesterFee) {
        this.roomNo = roomNo; this.type = type; this.capacity = capacity; this.semesterFee = semesterFee;
    }

    public int freeBeds() { return capacity - residentIds.size(); }

    public void addResident(int applicantId) {
        if (freeBeds() <= 0) throw new IllegalStateException("Room " + roomNo + " is full");
        residentIds.add(applicantId);
    }

    public void removeResident(int applicantId) { residentIds.remove(Integer.valueOf(applicantId)); }

    public String getRoomNo() { return roomNo; }
    public String getType() { return type; }
    public int getCapacity() { return capacity; }
    public double getSemesterFee() { return semesterFee; }
    public int getOccupied() { return residentIds.size(); }

    @Override public String toString() { return roomNo; }
}
