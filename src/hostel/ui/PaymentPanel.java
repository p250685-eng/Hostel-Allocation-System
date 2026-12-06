package hostel.ui;

import hostel.model.Applicant;
import hostel.model.Applicant.Status;
import hostel.repo.ReadOnlyRepository;
import hostel.service.PaymentService;
import hostel.service.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Dues tab: allotted students see their room and pay hostel dues. */
class PaymentPanel extends JPanel implements Refreshable {
    private final ReadOnlyRepository<Applicant> applicants;
    private final PaymentService payments;
    private final DefaultTableModel model = UiUtil.readOnlyModel("ID", "Name", "Room", "Total dues", "Paid", "Outstanding");
    private final JTable table = UiUtil.table(model, "No allotted students yet. Approve an allocation first.");
    private final HintTextField amount = new HintTextField(10, "Amount");

    PaymentPanel(ReadOnlyRepository<Applicant> applicants, PaymentService payments) {
        this.applicants = applicants; this.payments = payments;
        UiUtil.badgeColumn(table, "Outstanding", s -> s.equals("0") ? Theme.SUCCESS : Theme.DANGER);
        UiUtil.columnWidths(table, 40, 180, 80, 100, 100, 110);
        UiUtil.clearMarkOnEdit(amount);

        Card bottom = new Card("Record a payment (select a student; the full amount is filled in for you)").accent(Theme.EMERALD);
        bottom.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        bottom.add(new JLabel("Amount:")); bottom.add(amount);
        bottom.add(UiUtil.accent("Pay online", Theme.EMERALD, this::pay));

        setBorder(Theme.PAD);
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        add(UiUtil.tableCard(table, "Allotted students and their dues", Theme.EMERALD, false), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || table.getSelectedRow() < 0) return;
            applicants.findById(UiUtil.selectedId(table))
                    .ifPresent(a -> amount.setText(String.format("%.0f", a.getOutstandingDues())));
        });
    }

    private void pay() {
        Applicant a = applicants.findById(UiUtil.selectedId(table)).orElseThrow();
        UiUtil.FormCheck check = new UiUtil.FormCheck();
        Double value = check.check(amount, () -> Validator.number("Amount", amount.getText(), 0, 10_000_000));
        check.finish();
        payments.pay(a, value);
        refresh();
        amount.setText("");
        UiUtil.info(this, "Payment of " + UiUtil.money(value) + " recorded for " + a.getName() + ".");
    }

    @Override public void refresh() {
        model.setRowCount(0);
        for (Applicant a : applicants.findAll())
            if (a.getStatus() == Status.ALLOCATED)
                model.addRow(new Object[]{a.getId(), a.getName(), a.getRoomNo(), UiUtil.money(a.getDuesTotal()),
                        UiUtil.money(a.getDuesPaid()), UiUtil.money(a.getOutstandingDues())});
    }
}
