package bookbridge.ui;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/**
 * Runs service work OFF the Swing Event Dispatch Thread (EDT), so the window never freezes
 * (this matters once the work talks to a database), then hands the result back ON the EDT.
 * One single worker thread is used on purpose: service calls run one after another,
 * so two actions can never change the library at the same time.
 */
final class Background {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "bookbridge-worker");
        thread.setDaemon(true);
        return thread;
    });

    private Background() { }

    static <T> void submit(Callable<T> task, Consumer<T> onSuccess, Consumer<Throwable> onFailure) {
        WORKER.submit(() -> {
            try {
                T result = task.call();
                SwingUtilities.invokeLater(() -> onSuccess.accept(result));
            } catch (Throwable problem) {
                SwingUtilities.invokeLater(() -> onFailure.accept(problem));
            }
        });
    }
}
