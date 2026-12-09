package easyride.ui;

import easyride.application.*;
import easyride.domain.*;
import easyride.fare.FareOption;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.stream.Collectors;

final class BookingPage extends AppPage {
    private final JComboBox<Stop> pickup = track(new JComboBox<>(DemoStops.ALL.toArray(Stop[]::new)));
    private final JComboBox<Stop> destination = track(new JComboBox<>(DemoStops.ALL.toArray(Stop[]::new)));
    private final JComboBox<String> strategy;
    private final JCheckBox rain = track(new JCheckBox("Rain surcharge + BDT 50"));
    private final JCheckBox promo = track(new JCheckBox("Promo up to - BDT 20"));
    private final JTextArea fare = Theme.textArea();
    BookingPage(PageContext context) {
        super(context, PageId.BOOKING, "Choose your journey, preview the fare and send a request to a driver.");
        strategy = track(new JComboBox<>(context.service().strategies().toArray(String[]::new)));
        strategy.setSelectedItem("Nearest pickup"); destination.setSelectedIndex(1);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 14)); form.setOpaque(false);
        form.add(Theme.field("Pickup stop", pickup));
        form.add(Theme.field("Destination", destination));
        form.add(Theme.field("Matching policy", strategy));
        JPanel choices = new JPanel(new GridLayout(2, 1)); choices.setOpaque(false); choices.add(rain); choices.add(promo);
        JPanel inputs = new JPanel(new BorderLayout(0, 10)); inputs.setOpaque(false);
        inputs.add(form, BorderLayout.NORTH); inputs.add(choices, BorderLayout.SOUTH);
        JPanel map = Pictures.illustration(Pictures.MAP_PREVIEW, 160);
        JLabel caption = new JLabel("Sample map · New York", SwingConstants.CENTER); caption.setForeground(Theme.MUTED);
        caption.setLabelFor(map);
        JPanel previewMap = new JPanel(new BorderLayout(0, 4)); previewMap.setOpaque(false);
        previewMap.add(map, BorderLayout.CENTER); previewMap.add(caption, BorderLayout.SOUTH);
        JPanel left = new JPanel(new BorderLayout(0, 12)); left.setOpaque(false);
        left.add(inputs, BorderLayout.NORTH); left.add(previewMap, BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout(0, 14)); right.setOpaque(false);
        JLabel picture = new JLabel("Fare preview", Pictures.car(64), SwingConstants.LEFT);
        right.add(picture, BorderLayout.NORTH); right.add(new JScrollPane(fare), BorderLayout.CENTER);
        JButton preview = button("Preview fare", () -> preview(false));
        JButton compare = button("Compare drivers", () -> preview(true));
        JButton book = Theme.primary(button("Book ride", this::book));
        right.add(row(preview, compare, book), BorderLayout.SOUTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, Theme.padded(left), Theme.padded(right));
        split.setResizeWeight(0.46); split.setDividerLocation(425); split.setBorder(BorderFactory.createEmptyBorder());
        left.setMinimumSize(new Dimension(310, 350)); right.setMinimumSize(new Dimension(340, 350)); body.add(split);
        body.add(new JLabel("Distance is calculated automatically. Pay by Cash, bKash or Upay when the trip ends."), BorderLayout.SOUTH);
        clearPreview();
        java.util.List.of(pickup, destination, strategy).forEach(box -> box.addActionListener(e -> clearPreview()));
        rain.addActionListener(e -> clearPreview()); promo.addActionListener(e -> clearPreview());
    }
    private void clearPreview() { fare.setText("Preview this request to see the distance and each fare component.\n\nCompare drivers opens Matching lab with this same journey.\n\nYou pay only when the trip is completed."); }
    public BookingRequest request() {
        Set<FareOption> options = Map.of(FareOption.RAIN, rain.isSelected(), FareOption.PROMO, promo.isSelected())
                .entrySet().stream().filter(Map.Entry::getValue).map(Map.Entry::getKey).collect(Collectors.toSet());
        return new BookingRequest(context.operator().customerId(), (Stop) pickup.getSelectedItem(),
                (Stop) destination.getSelectedItem(), (String) strategy.getSelectedItem(), options);
    }
    private void preview(boolean openLab) {
        BookingRequest request = request();
        context.run(() -> context.service().preview(request), result -> {
            fare.setText("Distance: " + request.distanceKm() + " km\n\n" + result.fare().breakdown() + "\n\nTOTAL: " + result.fare().total() + "\n\nAvailable drivers: " + result.candidates().size()); fare.setCaretPosition(0);
            Optional.of(openLab).filter(Boolean::booleanValue).ifPresent(ignored -> context.showMatching(request, result));
        });
    }
    private void book() {
        BookingRequest request = request();
        context.mutate(() -> context.service().book(request), trip -> context.selectTrip(trip.id()), "Request sent. Waiting for your driver to accept.");
    }
}
