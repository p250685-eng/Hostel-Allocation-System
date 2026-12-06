package hostel.service;

import hostel.model.Applicant;

/** Strategy pattern: the hostel office can change how merit is scored without touching the allocator. */
public interface AllocationRule {
    double score(Applicant applicant);
    String describe();
}
