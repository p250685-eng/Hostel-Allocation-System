package hostel.ui;

import hostel.model.MaintenanceRequest;
import hostel.model.MaintenanceRequest.Status;
import hostel.model.Room;
import hostel.repo.Repository;
import hostel.service.ValidationException;
import hostel.service.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Maintenance tab: residents report problems and track them; the warden updates the status. */
class MaintenancePanel extends JPanel implements Refreshable {
    private final Repository<MaintenanceRequest> requests;
    private final List<Room> rooms;
    private final Session session;
    private final JComboBox<Room> room = new JComboBox<>();
    private final JComboBox<String> category = new JComboBox<>(new String[]{"Plumbing", "Electrical", "Furniture", "Cleaning", "Other"});
    private final JTextArea description = new JTextArea(4, 18);
    private final JComboBox<Status> status = new JComboBox<>(Status.values());
    private final DefaultTableModel model = UiUtil.readOnlyModel("ID", "Room", "Category", "Description", "Reported on", "Status");
    private final JTable table = UiUtil.table(model, "No maintenance requests yet.");

    MaintenancePanel(Repository<MaintenanceRequest> requests, List<Room> rooms, Session session) {
        this.requests = requests; this.rooms = rooms; this.session = session;
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setToolTipText("Describe the problem (at least 10 characters)");
        UiUtil.clearMarkOnEdit(description);
        Card form = UiUtil.form("Maintenance request", "Room *", room, "Category", category,
                "Problem *", new JScrollPane(description), "Status (warden)", status).accent(Theme.SKY);
        UiUtil.badgeColumn(table, "Status");
        UiUtil.columnWidths(table, 35, 60, 90, 260, 90, 90);

        setBorder(Theme.PAD);
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(14, 14));
        add(UiUtil.withButtons(form, UiUtil.accent("Report (Create)", Theme.SKY, this::report),
                UiUtil.button("Update", this::update), UiUtil.danger("Delete", this::delete)), BorderLayout.WEST);
        add(UiUtil.tableCard(table, "All requests", Theme.SKY, true), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelected(); });
    }

    /** Description must be present and meaningful (at least 10 characters); the box is outlined if not. */
    private String readDescription() {
        UiUtil.FormCheck check = new UiUtil.FormCheck();
        String text = check.check(description, () -> {
            String t = Validator.required("Problem description", description.getText());
            if (t.length() < 10) throw new ValidationException("Please describe the problem in at least 10 characters.");
            return t;
        });
        check.finish();
        return text;
    }

    private void report() {
        Room r = (Room) room.getSelectedItem();
        if (r == null || r.getOccupied() == 0) throw new ValidationException("Only rooms with a resident can report a problem.");
        MaintenanceRequest req = requests.create(new MaintenanceRequest(r.getRoomNo(), (String) category.getSelectedItem(), readDescription()));
        description.setText("");
        refresh();
        UiUtil.info(this, "Request #" + req.getId() + " reported for room " + r.getRoomNo() + ". Track it in the list.");
    }

    private void update() {
        MaintenanceRequest req = selected();
        if (!session.isWarden() && status.getSelectedItem() != req.getStatus())
            throw new ValidationException("Only the warden can change the status.");
        req.edit((String) category.getSelectedItem(), readDescription(), (Status) status.getSelectedItem());
        requests.update(req);
        refresh();
        UiUtil.info(this, "Request #" + req.getId() + " updated (" + req.getStatus() + ").");
    }

    private void delete() {
        MaintenanceRequest req = selected();
        if (UiUtil.confirm(this, "Delete request #" + req.getId() + "?")) {
            requests.delete(req.getId());
            refresh();
            UiUtil.info(this, "Request #" + req.getId() + " deleted.");
        }
    }

    private MaintenanceRequest selected() { return requests.findById(UiUtil.selectedId(table)).orElseThrow(); }

    private void loadSelected() {
        if (table.getSelectedRow() < 0) return;
        MaintenanceRequest r = selected();
        category.setSelectedItem(r.getCategory()); description.setText(r.getDescription()); status.setSelectedItem(r.getStatus());
    }

    @Override public void refresh() {
        Object current = room.getSelectedItem();
        room.removeAllItems();
        rooms.forEach(room::addItem);
        if (current != null) room.setSelectedItem(current);
        model.setRowCount(0);
        for (MaintenanceRequest r : requests.findAll())
            model.addRow(new Object[]{r.getId(), r.getRoomNo(), r.getCategory(), r.getDescription(),
                    r.getReportedOn().format(Validator.DATE), r.getStatus()});
    }
}
