package hostel.service;

import hostel.model.Applicant;
import hostel.model.Applicant.Status;
import hostel.repo.Repository;

/** SRP: hostel dues are a separate reason to change from room allocation, so they live in their own class. */
public class PaymentService {
    private final Repository<Applicant> applicants;

    public PaymentService(Repository<Applicant> applicants) { this.applicants = applicants; }

    public void pay(Applicant a, double amount) {
        if (a.getStatus() != Status.ALLOCATED) throw new ValidationException("Only allotted students have dues.");
        if (amount <= 0) throw new ValidationException("Payment amount must be greater than zero.");
        if (amount > a.getOutstandingDues())
            throw new ValidationException("Amount exceeds outstanding dues of " + a.getOutstandingDues() + ".");
        a.addPayment(amount);
        applicants.update(a);
    }
}
