package bookbridge;

import bookbridge.repository.InMemoryLibraryRepository;
import bookbridge.service.LibraryService;
import bookbridge.ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Starts the BookBridge Swing application.
 * Storage is in memory for now; a JDBC repository will replace it without changing the screens.
 */
public final class BookBridgeApp {
    private BookBridgeApp() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignored) {
                // The default look is perfectly fine if the system look is not available.
                System.err.println("System look and feel not available; using the default.");
            }
            new MainFrame(new LibraryService(new InMemoryLibraryRepository())).setVisible(true);
        });
    }
}
