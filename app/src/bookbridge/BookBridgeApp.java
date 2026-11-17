package bookbridge;

import bookbridge.exception.StorageException;
import bookbridge.repository.DbConfig;
import bookbridge.repository.InMemoryLibraryRepository;
import bookbridge.repository.JdbcLibraryRepository;
import bookbridge.repository.LibraryRepository;
import bookbridge.service.LibraryService;
import bookbridge.ui.MainFrame;
import bookbridge.ui.Theme;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Starts the BookBridge Swing application.
 * It connects to the MariaDB database named in db.properties. If the database cannot be reached, a message
 * explains why and the user chooses: fix it and start again, or try the screens with TEMPORARY memory
 * (nothing is saved in that mode, and the window title says so).
 */
public final class BookBridgeApp {
    private BookBridgeApp() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.loadSavedMode();
            Theme.install();
            String where;
            LibraryRepository repository;
            try {
                DbConfig config = DbConfig.load();
                JdbcLibraryRepository jdbc = new JdbcLibraryRepository(config);
                jdbc.checkConnection();
                repository = jdbc;
                where = "Database: " + config.databaseName();
            } catch (StorageException problem) {
                Object[] choices = {"Use temporary memory (not saved)", "Exit"};
                int choice = JOptionPane.showOptionDialog(null,
                        problem.getMessage() + "\n\nYou can fix this and start BookBridge again, or try the screens "
                                + "with temporary memory. Nothing is saved in that mode.",
                        "BookBridge cannot reach the database", JOptionPane.DEFAULT_OPTION,
                        JOptionPane.WARNING_MESSAGE, null, choices, choices[1]);
                if (choice != 0) return;
                repository = new InMemoryLibraryRepository();
                where = "TEMPORARY memory - nothing is saved";
            }
            MainFrame frame = new MainFrame(new LibraryService(repository));
            frame.setTitle(frame.getTitle() + "  [" + where + "]");
            frame.setVisible(true);
        });
    }
}
