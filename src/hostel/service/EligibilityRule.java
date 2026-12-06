package hostel.service;

import hostel.model.Applicant;
import java.util.Optional;

/** OCP: a new eligibility rule is a new class implementing this interface; the allocator is not edited. */
public interface EligibilityRule {
    /** Returns why the applicant is not eligible, or empty if eligible. */
    Optional<String> rejectionReason(Applicant applicant);
}
