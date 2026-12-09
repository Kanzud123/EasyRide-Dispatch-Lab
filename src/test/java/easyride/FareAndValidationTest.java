package easyride;


import easyride.application.BookingRequest;
import easyride.domain.*;
import easyride.fare.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class FareAndValidationTest {
    private final FarePolicy policy = new FarePolicy();
    @Test void baseFareUsesOriginalThirtyBdtRate() {
        assertEquals(Money.bdt("150.00"), policy.quote(new BigDecimal("5"), Set.of()).total());
    }
    @Test void decoratorsComposeRainThenPromoRegardlessOfInputOrder() {
        var quote = policy.quote(new BigDecimal("5"), Set.of(FareOption.PROMO, FareOption.RAIN));
        assertEquals(Money.bdt("180.00"), quote.total());
        assertEquals(List.of(15000L, 5000L, -2000L), quote.lines().stream().map(FareLine::poisha).toList());
    }
    @Test void promoCannotMakeFareNegativeAndBreakdownStillSums() {
        var quote = policy.quote(new BigDecimal("0.1"), Set.of(FareOption.PROMO));
        assertEquals(0, quote.total().poisha());
        assertEquals(-300, quote.lines().get(1).poisha());
    }
    @Test void roundsHalfUpToOnePoisha() {
        assertEquals(304, policy.quote(new BigDecimal("0.1011666667"), Set.of()).total().poisha());
    }
    @Test void quoteLinesCannotBeMutated() {
        assertThrows(UnsupportedOperationException.class, () -> policy.quote(BigDecimal.ONE, Set.of()).lines().clear());
    }
    @ParameterizedTest @ValueSource(strings={"0", "-1", "0.09", "100.01"})
    void rejectsOutOfRangeDistance(String value) {
        assertThrows(RuleViolation.class, () -> policy.quote(new BigDecimal(value), Set.of()));
    }
    @ParameterizedTest @ValueSource(strings={"-0.001", "12.345", "abc", "NaN", "1e999"})
    void moneyRejectsInvalidAmounts(String value) { assertThrows(RuleViolation.class, () -> Money.bdt(value)); }
    @Test void acceptsExactDecimalMoney() { assertEquals(1001, Money.bdt("10.01").poisha()); }
    @Test void sameStopCannotBeBooked() {
        assertThrows(RuleViolation.class, () -> new BookingRequest("C01", TestSupport.PICKUP, TestSupport.PICKUP,
                "Nearest pickup", Set.of()));
    }
    @Test void systemCalculatesRouteDistanceFromTheStops() {
        assertEquals(new BigDecimal("3.97"), TestSupport.request("C01").distanceKm());
    }
    @ParameterizedTest @CsvSource({"91,0", "0,181", "-91,0", "0,-181", "NaN,0", "0,Infinity"})
    void rejectsInvalidCoordinates(double lat, double lon) {
        assertThrows(RuleViolation.class, () -> new GeoPoint(lat, lon));
    }
    @Test void rejectsInvalidDriverRating() {
        assertThrows(RuleViolation.class, () -> new Driver("D", "Driver", 5.1, TestSupport.PICKUP.point(), true));
    }
}
