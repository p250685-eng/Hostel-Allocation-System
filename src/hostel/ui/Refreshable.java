package hostel.ui;

/** Implemented by every tab so MainFrame can reload its data when it is shown. */
public interface Refreshable {
    void refresh();
}
