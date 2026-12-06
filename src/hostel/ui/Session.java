package hostel.ui;

/** Holds the current user role. Role decides which tabs are usable and whether personal data is masked. */
public class Session {
    public enum Role { WARDEN, STUDENT, GUARD }

    private Role role = Role.WARDEN;

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isWarden() { return role == Role.WARDEN; }

    /** Privacy rule: only the warden sees full CNIC/phone numbers; everyone else sees the last 4 digits. */
    public String protect(String sensitive) {
        if (isWarden() || sensitive.length() <= 4) return sensitive;
        return "*".repeat(sensitive.length() - 4) + sensitive.substring(sensitive.length() - 4);
    }
}
