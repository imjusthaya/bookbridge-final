package bookbridge.ui;

import bookbridge.exception.ValidationException;
import bookbridge.service.LibraryService;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** What each screen panel may ask of the main window. Panels never create or own the service. */
interface UiContext {

    LibraryService service();

    /** The date typed in the "Library date" box, or a ValidationException if it is not a valid date. */
    LocalDate libraryDate() throws ValidationException;

    /**
     * Runs the task on the worker thread, then calls onSuccess on the EDT.
     * The window is marked busy meanwhile; if it is already busy the new action is ignored.
     * Errors are shown to the user automatically.
     */
    <T> void run(Callable<T> task, Consumer<T> onSuccess);

    /** Reloads the screen being shown from the service (after any change). */
    void refreshAll();

    /** Switches to another screen. */
    void showPage(Page page);

    /** Loads the sample members and books (same as File > Load sample data). */
    void loadSampleData();

    void setStatus(String message);

    /** Shows a message dialog for an error (expected rule problems show as warnings). */
    void showError(Throwable problem);
}
