package hostel.service;

import hostel.model.Applicant;

/** Default merit rule: 70% academic result (CGPA out of 4) + 30% distance from home (capped at 300 km). */
public class MeritScoreRule implements AllocationRule {
    private static final double MAX_DISTANCE_KM = 300;

    @Override public double score(Applicant a) {
        double academic = a.getCgpa() / 4.0 * 70;
        double distance = Math.min(a.getDistanceKm(), MAX_DISTANCE_KM) / MAX_DISTANCE_KM * 30;
        return Math.round((academic + distance) * 100) / 100.0;
    }

    @Override public String describe() { return "70% CGPA + 30% distance (max 300 km)"; }
}
