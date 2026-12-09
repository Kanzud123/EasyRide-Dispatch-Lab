package easyride.fare;

import easyride.domain.Money;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
public record FareQuote(List<FareLine> lines) {
    public FareQuote { lines = List.copyOf(lines); }
    public Money total() { return new Money(lines.stream().mapToLong(FareLine::poisha).sum()); }
    public FareQuote append(FareLine line) {
        return new FareQuote(Stream.concat(lines.stream(), Stream.of(line)).toList());
    }
    public String breakdown() { return lines.stream().map(FareLine::toString).collect(Collectors.joining("\n")); }
}
