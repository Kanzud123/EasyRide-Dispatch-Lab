package easyride.ui;

import easyride.application.*;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.stream.IntStream;

final class MatchingPage extends AppPage {
    private final JComboBox<String> policy;
    private final JTextArea journey = Theme.textArea();
    private final ReadOnlyTableModel ranks = new ReadOnlyTableModel("Rank", "Driver", "Rating", "Pickup km");
    private Optional<BookingRequest> base = Optional.empty();
    MatchingPage(PageContext context) {
        super(context, PageId.MATCHING, "Compare driver rankings for the journey selected on the booking page.");
        policy = track(new JComboBox<>(context.service().strategies().toArray(String[]::new)));
        policy.getAccessibleContext().setAccessibleName("Lab matching policy");
        journey.setRows(5);
        JPanel top = new JPanel(new BorderLayout(0, 12)); top.setOpaque(false); top.add(journey, BorderLayout.CENTER);
        top.add(row(new JLabel("Policy"), policy, Theme.primary(button("Run comparison", this::compare))), BorderLayout.SOUTH);
        body.add(top, BorderLayout.NORTH); body.add(new JScrollPane(Theme.table(ranks)), BorderLayout.CENTER);
        body.add(new JLabel("Pickup km is straight-line distance. Driver locations and ratings are demo inputs."), BorderLayout.SOUTH);
        policy.addActionListener(e -> {
            ranks.replaceRows(java.util.List.of());
            base.ifPresent(request -> journey.setText("Journey: " + request.pickup() + " to " + request.destination()
                    + "\nSelected policy: " + policy.getSelectedItem() + "\nRun comparison to see an up-to-date ranking."));
        });
    }
    public void enter() { prepare(context.bookingRequest()); }
    private void prepare(BookingRequest request) {
        base = Optional.of(request); policy.setSelectedItem(request.strategy()); ranks.replaceRows(java.util.List.of());
        journey.setText("Journey: " + request.pickup() + " to " + request.destination() + "\nRoute distance: " + request.distanceKm()
                + " km\nRun a comparison to see the ranking.");
    }
    private void compare() {
        BookingRequest original = base.orElseThrow();
        BookingRequest request = new BookingRequest(original.customerId(), original.pickup(), original.destination(),
                (String) policy.getSelectedItem(), original.options());
        context.run(() -> context.service().preview(request), result -> accept(request, result));
    }
    public void accept(BookingRequest request, BookingPreview result) {
        base = Optional.of(request); policy.setSelectedItem(request.strategy());
        ranks.replaceRows(IntStream.range(0, result.candidates().size()).mapToObj(i -> {
            var c = result.candidates().get(i);
            return new Object[]{i + 1, c.driver().name(), c.driver().rating(), BigDecimal.valueOf(c.pickupKm()).setScale(3, RoundingMode.HALF_UP)};
        }).toList());
        journey.setText("Journey: " + request.pickup() + " to " + request.destination() + "\n" + request.strategy() + ": " + result.explanation()
                + "\nFare: " + result.fare().total() + "    Available candidates: " + result.candidates().size() + "\nBooking checks this availability again.");
        journey.setCaretPosition(0);
    }
}
