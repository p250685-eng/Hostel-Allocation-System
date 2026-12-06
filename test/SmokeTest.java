import hostel.AppContext;
import hostel.model.Applicant;
import hostel.service.*;
import hostel.service.AllocationService.Proposal;
import java.util.List;

/** Console checks of validation, ranking, approval, payment and delete. Run: java -cp out:testout SmokeTest */
public class SmokeTest {
    static int failures = 0;
    static void check(String label, boolean ok) { System.out.println((ok ? "PASS  " : "FAIL  ") + label); if (!ok) failures++; }
    static boolean rejects(Runnable r) { try { r.run(); return false; } catch (ValidationException e) { return true; } }

    public static void main(String[] args) {
        check("45/02/2000 rejected", rejects(() -> Validator.date("DOB", "45/02/2000")));
        check("30/02/2000 rejected", rejects(() -> Validator.date("DOB", "30/02/2000")));
        check("15/08/2005 accepted", Validator.date("DOB", "15/08/2005") != null);
        check("CGPA 4.5 rejected", rejects(() -> Validator.number("CGPA", "4.5", 0, 4)));
        check("CGPA abc rejected", rejects(() -> Validator.number("CGPA", "abc", 0, 4)));
        check("short CNIC rejected", rejects(() -> Validator.cnic("12345")));
        check("bad email rejected", rejects(() -> Validator.email("no-at-sign")));
        check("bad document rejected", rejects(() -> Validator.document("notes.exe")));
        check("empty name rejected", rejects(() -> Validator.name("Name", " ")));

        AppContext ctx = new AppContext();
        List<Proposal> draft = ctx.allocation.draftAllocation();
        draft.forEach(p -> System.out.printf("  %-12s eligible=%-5s score=%5.2f room=%s (%s)%n",
                p.applicant.getName(), p.eligible, p.score, p.room, p.remark));
        check("6 applicants in draft", draft.size() == 6);
        check("top rank is Ayesha", draft.get(0).applicant.getName().equals("Ayesha Khan"));
        check("Hira (8 km) ineligible", draft.stream().anyMatch(p -> p.applicant.getName().equals("Hira Noor") && !p.eligible));
        check("Zain (CGPA 1.8) ineligible", draft.stream().anyMatch(p -> p.applicant.getName().equals("Zain Raza") && !p.eligible));

        ctx.allocation.approve(draft);
        Applicant ayesha = ctx.applicants.findById(1).get();
        check("Ayesha allocated", ayesha.getStatus() == Applicant.Status.ALLOCATED);
        check("Ayesha dues set", ayesha.getOutstandingDues() > 0);
        check("overpayment rejected", rejects(() -> ctx.payments.pay(ayesha, 1_000_000)));
        ctx.payments.pay(ayesha, 10000);
        check("payment reduces dues", ayesha.getOutstandingDues() == ayesha.getDuesTotal() - 10000);

        ctx.allocation.withdraw(1);
        check("delete removes applicant", ctx.applicants.findById(1).isEmpty());
        check("delete frees bed", ctx.rooms.stream().mapToInt(r -> r.getOccupied()).sum() == 3);
        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " FAILED");
    }
}
