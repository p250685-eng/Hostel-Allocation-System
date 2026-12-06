package hostel.ui;

import hostel.model.Applicant;
import hostel.model.Applicant.Status;
import hostel.model.VisitorEntry;
import hostel.repo.ReadOnlyRepository;
import hostel.repo.Repository;
import hostel.service.ValidationException;
import hostel.service.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;

/** Visitors tab: guards log visitors, mark exits, and see which entries were late. */
class VisitorPanel extends JPanel implements Refreshable {
    private final Repository<VisitorEntry> visitors;
    private final ReadOnlyRepository<Applicant> applicants;   // read-only: the guard never edits students
    private final Session session;
    private final HintTextField visitorName = new HintTextField(11, "e.g. Kamran Ali"),
            visitorPhone = new HintTextField(11, "03001234567"),
            purpose = new HintTextField(11, "e.g. Family visit"),
            entryTime = new HintTextField(11, "dd/MM/yyyy HH:mm");
    private final JComboBox<Applicant> resident = new JComboBox<>();
    private final DefaultTableModel model = UiUtil.readOnlyModel(
            "ID", "Visitor", "Phone", "Visiting", "Purpose", "Entry", "Exit", "Late entry?");
    private final JTable table = UiUtil.table(model, "No visitors logged yet.");

    VisitorPanel(Repository<VisitorEntry> visitors, ReadOnlyRepository<Applicant> applicants, Session session) {
        this.visitors = visitors; this.applicants = applicants; this.session = session;
        Card form = UiUtil.form("Log a visitor", "Visitor name *", visitorName, "Visitor phone *", visitorPhone,
                "Visiting resident *", resident, "Purpose *", purpose, "Entry time *", entryTime).accent(Theme.TEAL);
        UiUtil.clearMarkOnEdit(visitorName, visitorPhone, purpose, entryTime);
        UiUtil.badgeColumn(table, "Late entry?");
        UiUtil.badgeColumn(table, "Exit");
        UiUtil.columnWidths(table, 30, 100, 100, 100, 95, 115, 105, 95);

        setBorder(Theme.PAD);
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(14, 14));
        add(UiUtil.withButtons(form, UiUtil.accent("Log entry (Create)", Theme.TEAL, this::logEntry),
                UiUtil.button("Mark exit (Update)", this::markExit), UiUtil.danger("Delete", this::delete)), BorderLayout.WEST);
        add(UiUtil.tableCard(table, "Visitor log", Theme.TEAL, true), BorderLayout.CENTER);
        resetEntryTime();
    }

    private void resetEntryTime() {
        entryTime.setText(LocalDateTime.now().withSecond(0).withNano(0).format(Validator.DATE_TIME));
    }

    private void logEntry() {
        UiUtil.FormCheck check = new UiUtil.FormCheck();
        String vName = check.check(visitorName, () -> Validator.name("Visitor name", visitorName.getText()));
        String vPhone = check.check(visitorPhone, () -> Validator.phone("Visitor phone", visitorPhone.getText()));
        String why = check.check(purpose, () -> Validator.required("Purpose", purpose.getText()));
        LocalDateTime when = check.check(entryTime, () -> {
            LocalDateTime t = Validator.dateTime("Entry time", entryTime.getText());
            if (t.isAfter(LocalDateTime.now().plusMinutes(1))) throw new ValidationException("Entry time cannot be in the future.");
            return t;
        });
        check.finish();
        Applicant host = (Applicant) resident.getSelectedItem();
        if (host == null) throw new ValidationException("Select the resident being visited (only allotted students appear).");

        VisitorEntry entry = visitors.create(new VisitorEntry(vName, vPhone, host.getId(), why, when));
        visitorName.setText(""); visitorPhone.setText(""); purpose.setText("");
        resetEntryTime();
        refresh();
        UiUtil.info(this, "Logged " + vName + " visiting " + host.getName() + (entry.isLateEntry() ? " (LATE ENTRY)." : "."));
    }

    private void markExit() {
        VisitorEntry v = selected();
        if (v.getExitTime() != null) throw new ValidationException("This visitor has already left.");
        v.setExitTime(LocalDateTime.now());
        visitors.update(v);
        refresh();
        UiUtil.info(this, v.getVisitorName() + " marked as left.");
    }

    private void delete() {
        VisitorEntry v = selected();
        if (UiUtil.confirm(this, "Delete the record for " + v.getVisitorName() + "?")) {
            visitors.delete(v.getId());
            refresh();
            UiUtil.info(this, "Record deleted.");
        }
    }

    private VisitorEntry selected() { return visitors.findById(UiUtil.selectedId(table)).orElseThrow(); }

    @Override public void refresh() {
        resident.removeAllItems();
        for (Applicant a : applicants.findAll()) if (a.getStatus() == Status.ALLOCATED) resident.addItem(a);
        model.setRowCount(0);
        for (VisitorEntry v : visitors.findAll()) {
            String host = applicants.findById(v.getResidentId()).map(Applicant::getName).orElse("(removed)");
            model.addRow(new Object[]{v.getId(), v.getVisitorName(), session.protect(v.getVisitorPhone()), host,
                    v.getPurpose(), v.getEntryTime().format(Validator.DATE_TIME),
                    v.getExitTime() == null ? "Inside" : v.getExitTime().format(Validator.DATE_TIME),
                    v.isLateEntry() ? "LATE" : "No"});
        }
    }
}
