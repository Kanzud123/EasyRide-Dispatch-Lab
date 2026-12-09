package easyride.ui;

import easyride.application.*;
import easyride.auth.AuthService;
import easyride.auth.Operator;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;
interface PageContext {
    DispatchOperations service();
    BookingRequest bookingRequest();
    void navigate(PageId page);
    void safely(Runnable action);
    <T> void run(Supplier<T> action, Consumer<T> success);
    <T> void mutate(Supplier<T> action, Consumer<T> success, String message);
    void selectTrip(String id);
    void showMatching(BookingRequest request, BookingPreview preview);
    Operator operator();
    AuthService accounts();
    void createDriverLogin(String driverId, String username, char[] password);
    void reportSaved(Path path);
}
