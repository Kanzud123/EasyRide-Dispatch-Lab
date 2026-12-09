package easyride.ui;

import javax.swing.SwingWorker;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** EDT-owned worker coordinator. Disposed login/workspace screens ignore old callbacks. */
final class UiTasks {
    private final Consumer<Boolean> busy;
    private final Consumer<Throwable> errors;
    private long generation;
    UiTasks(Consumer<Boolean> busy, Consumer<Throwable> errors) { this.busy = busy; this.errors = errors; }
    void invalidate() { generation++; }
    <T> void run(Supplier<T> work, Consumer<T> success) {
        long started = generation; busy.accept(true);
        new SwingWorker<T, Void>() {
            protected T doInBackground() { return work.get(); }
            protected void done() {
                Optional.of(started).filter(value -> value == generation).ifPresent(value -> {
                    try { success.accept(get()); }
                    catch (InterruptedException ex) { Thread.currentThread().interrupt(); errors.accept(ex); }
                    catch (ExecutionException ex) { errors.accept(ex.getCause()); }
                    catch (RuntimeException ex) { errors.accept(ex); }
                    finally { busy.accept(false); }
                });
            }
        }.execute();
    }
}
