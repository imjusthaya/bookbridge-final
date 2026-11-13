package bookbridge;

import bookbridge.repository.InMemoryLibraryRepository;
import bookbridge.service.LibraryService;
import bookbridge.ui.MainFrame;
import bookbridge.ui.Theme;
import javax.swing.SwingUtilities;

/**
 * Starts the BookBridge Swing application.
 * Storage is in memory for now; a JDBC repository will replace it without changing the screens.
 */
public final class BookBridgeApp {
    private BookBridgeApp() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainFrame(new LibraryService(new InMemoryLibraryRepository())).setVisible(true);
        });
    }
}
