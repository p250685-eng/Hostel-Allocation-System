package hostel.service;

import hostel.model.Applicant;
import hostel.model.Applicant.Status;
import hostel.model.Room;
import hostel.repo.Repository;

import java.util.*;

/**
 * SRP: only ranks applicants and assigns beds. Eligibility, merit scoring and storage are injected
 * abstractions (DIP), so each can change without editing this class (OCP).
 */
public class AllocationService {

    /** One row of the draft ranking shown to the warden. */
    public static final class Proposal {
        public final Applicant applicant;
        public final double score;
        public final boolean eligible;
        public final Room room;      // null if not eligible or no bed left
        public final String remark;

        Proposal(Applicant applicant, double score, boolean eligible, Room room, String remark) {
            this.applicant = applicant; this.score = score; this.eligible = eligible;
            this.room = room; this.remark = remark;
        }
    }

    private final Repository<Applicant> applicants;
    private final List<Room> rooms;
    private final AllocationRule meritRule;
    private final EligibilityRule eligibility;

    public AllocationService(Repository<Applicant> applicants, List<Room> rooms,
                             AllocationRule meritRule, EligibilityRule eligibility) {
        this.applicants = applicants; this.rooms = rooms; this.meritRule = meritRule; this.eligibility = eligibility;
    }

    public String describeMeritRule() { return meritRule.describe(); }

    /** Builds a ranked draft without changing any data. Pending and waitlisted applicants are considered. */
    public List<Proposal> draftAllocation() {
        Map<Room, Integer> freeBeds = new LinkedHashMap<>();
        for (Room r : rooms) freeBeds.put(r, r.freeBeds());

        List<Applicant> eligible = new ArrayList<>();
        List<Proposal> rejected = new ArrayList<>();
        for (Applicant a : applicants.findAll()) {
            if (a.getStatus() != Status.PENDING && a.getStatus() != Status.WAITLISTED) continue;
            Optional<String> reason = eligibility.rejectionReason(a);
            if (reason.isPresent()) rejected.add(new Proposal(a, meritRule.score(a), false, null, reason.get()));
            else eligible.add(a);
        }

        // Highest merit first; ties go to the earlier application (lower id), so results are deterministic.
        eligible.sort(Comparator.comparingDouble(meritRule::score).reversed().thenComparingInt(Applicant::getId));

        List<Proposal> result = new ArrayList<>();
        for (Applicant a : eligible) {
            Room room = pickRoom(a, freeBeds);
            String remark = room == null ? "Waitlisted - no bed available"
                    : room.getType().equals(a.getRoomPreference()) ? "Preference met" : "Preference unavailable";
            if (room != null) freeBeds.merge(room, -1, Integer::sum);
            result.add(new Proposal(a, meritRule.score(a), true, room, remark));
        }
        result.addAll(rejected);
        return result;
    }

    /** Preferred room type first, otherwise any room with a free bed. */
    private Room pickRoom(Applicant a, Map<Room, Integer> freeBeds) {
        for (Room r : rooms) if (r.getType().equals(a.getRoomPreference()) && freeBeds.get(r) > 0) return r;
        for (Room r : rooms) if (freeBeds.get(r) > 0) return r;
        return null;
    }

    /** Applies a draft the warden approved. Beds are re-checked in case data changed since the draft. */
    public void approve(List<Proposal> draft) {
        for (Proposal p : draft) {
            Applicant a = p.applicant;
            if (!p.eligible) {
                a.markRejected(p.remark);
            } else if (p.room != null && p.room.freeBeds() > 0) {
                p.room.addResident(a.getId());
                a.allocate(p.room);
            } else {
                a.markWaitlisted("No bed available");
            }
            applicants.update(a);
        }
    }

    /** Deletes an applicant and frees their bed if they had one. */
    public void withdraw(int applicantId) {
        for (Room r : rooms) r.removeResident(applicantId);
        applicants.delete(applicantId);
    }
}
