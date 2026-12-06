package hostel.service;

import hostel.model.Applicant;
import java.util.Optional;

/** Default criteria set by the hostel office: minimum CGPA and minimum distance from home. */
public class CgpaDistanceRule implements EligibilityRule {
    private double minCgpa = 2.0, minDistanceKm = 10;

    public void set(double minCgpa, double minDistanceKm) { this.minCgpa = minCgpa; this.minDistanceKm = minDistanceKm; }

    @Override public Optional<String> rejectionReason(Applicant a) {
        if (a.getCgpa() < minCgpa) return Optional.of("CGPA below " + minCgpa);
        if (a.getDistanceKm() < minDistanceKm) return Optional.of("Lives within " + minDistanceKm + " km");
        return Optional.empty();
    }
}
