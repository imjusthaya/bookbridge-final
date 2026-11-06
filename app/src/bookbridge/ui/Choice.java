package bookbridge.ui;

/** One item in a drop-down list: a hidden key (such as an ISBN) and the text the user sees. */
record Choice(String key, String label) {
    @Override
    public String toString() {
        return label;
    }
}
