package hostel.ui;

import hostel.model.Applicant;
import hostel.repo.Repository;
import hostel.service.AllocationService;
import hostel.service.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

/** Applications tab: full CRUD on applicants (the main entity). */
class ApplicantPanel extends JPanel implements Refreshable {
    private final Repository<Applicant> applicants;
    private final AllocationService allocation;
    private final Session session;

    private final HintTextField name = new HintTextField(13, "e.g. Ayesha Khan"),
            cnic = new HintTextField(13, "13 digits, no dashes"),
            email = new HintTextField(13, "name@example.com"),
            phone = new HintTextField(13, "03001234567"),
            dob = new HintTextField(13, "dd/MM/yyyy"),
            cgpa = new HintTextField(13, "0.0 to 4.0"),
            distance = new HintTextField(13, "km from your home"),
            document = new HintTextField(14, "PDF, JPG or PNG");
    private final JComboBox<String> preference = new JComboBox<>(new String[]{"Single", "Double", "Triple"});
    private final DefaultTableModel model = UiUtil.readOnlyModel(
            "ID", "Name", "CNIC", "CGPA", "Dist. (km)", "Preference", "Status", "Room");
    private final JTable table = UiUtil.table(model, "No applications yet. Fill in the form and press Submit.");

    ApplicantPanel(Repository<Applicant> applicants, AllocationService allocation, Session session) {
        this.applicants = applicants; this.allocation = allocation; this.session = session;

        JButton browse = UiUtil.button("Browse...", () -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) document.setText(chooser.getSelectedFile().getName());
        });
        JPanel documentRow = new JPanel(new BorderLayout(4, 0));
        documentRow.add(document, BorderLayout.CENTER);
        documentRow.add(browse, BorderLayout.EAST);

        Card form = UiUtil.form("Application form",
                "Full name *", name, "CNIC *", cnic, "Email *", email,
                "Phone *", phone, "Date of birth *", dob,
                "CGPA *", cgpa, "Distance (km) *", distance,
                "Room preference", preference, "Document *", documentRow).accent(Theme.INDIGO);
        UiUtil.clearMarkOnEdit(name, cnic, email, phone, dob, cgpa, distance, document);

        UiUtil.badgeColumn(table, "Status");
        UiUtil.columnWidths(table, 30, 110, 120, 55, 80, 90, 100, 55);
        setBorder(Theme.PAD);
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(14, 14));
        add(UiUtil.withButtons(form,
                UiUtil.accent("Submit (Create)", Theme.INDIGO, this::create), UiUtil.button("Update", this::update),
                UiUtil.danger("Delete", this::delete), UiUtil.button("Clear", this::clearForm)), BorderLayout.WEST);
        add(UiUtil.tableCard(table, "All applications", Theme.INDIGO, true), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelected(); });
    }

    /** Checks every field; all bad fields are outlined in red and the first problem is reported. */
    private Applicant readForm() {
        UiUtil.FormCheck check = new UiUtil.FormCheck();
        String n = check.check(name, () -> Validator.name("Full name", name.getText()));
        String c = check.check(cnic, () -> Validator.cnic(cnic.getText()));
        String e = check.check(email, () -> Validator.email(email.getText()));
        String p = check.check(phone, () -> Validator.phone("Phone", phone.getText()));
        LocalDate d = check.check(dob, () -> Validator.dateOfBirth(dob.getText()));
        Double g = check.check(cgpa, () -> Validator.number("CGPA", cgpa.getText(), 0, 4));
        Double km = check.check(distance, () -> Validator.number("Distance", distance.getText(), 0, 2000));
        String doc = check.check(document, () -> Validator.document(document.getText()));
        check.finish();
        return new Applicant(n, c, e, p, d, g, km, (String) preference.getSelectedItem(), doc);
    }

    private void create() {
        Applicant a = applicants.create(readForm());
        clearForm();
        refresh();
        UiUtil.info(this, "Application submitted for " + a.getName() + " (ID " + a.getId() + ").");
    }

    private void update() {
        Applicant old = selected();
        Applicant edited = readForm();
        edited.setId(old.getId());
        edited.copyAllocationStateFrom(old);
        applicants.update(edited);
        refresh();
        UiUtil.info(this, "Updated the application of " + edited.getName() + ".");
    }

    private void delete() {
        Applicant a = selected();
        if (!UiUtil.confirm(this, "Delete application of " + a.getName() + "?")) return;
        allocation.withdraw(a.getId());
        clearForm();
        refresh();
        UiUtil.info(this, "Deleted the application of " + a.getName() + ".");
    }

    private Applicant selected() { return applicants.findById(UiUtil.selectedId(table)).orElseThrow(); }

    private void loadSelected() {
        if (table.getSelectedRow() < 0) return;
        Applicant a = selected();
        name.setText(a.getName()); cnic.setText(a.getCnic()); email.setText(a.getEmail());
        phone.setText(a.getPhone()); dob.setText(a.getDateOfBirth().format(Validator.DATE));
        cgpa.setText(String.valueOf(a.getCgpa())); distance.setText(String.valueOf(a.getDistanceKm()));
        preference.setSelectedItem(a.getRoomPreference()); document.setText(a.getDocumentName());
    }

    private void clearForm() {
        for (JTextField f : new JTextField[]{name, cnic, email, phone, dob, cgpa, distance, document}) {
            f.setText("");
            UiUtil.mark(f, false);
        }
        preference.setSelectedIndex(0);
        table.clearSelection();
    }

    @Override public void refresh() {
        model.setRowCount(0);
        for (Applicant a : applicants.findAll())
            model.addRow(new Object[]{a.getId(), a.getName(), session.protect(a.getCnic()),
                    a.getCgpa(), a.getDistanceKm(), a.getRoomPreference(), a.getStatus(), a.getRoomNo()});
    }
}
