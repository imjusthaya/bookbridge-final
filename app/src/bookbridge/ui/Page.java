package bookbridge.ui;

/** The screens of the application. The sidebar, the dashboard cards and the quick actions all use this. */
public enum Page {
    DASHBOARD("Dashboard"),
    BOOKS("Books"),
    MEMBERS("Members"),
    CIRCULATION("Circulation"),
    REPORTS("Reports");

    private final String label;

    Page(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
