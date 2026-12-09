package easyride.fare;

import java.math.BigDecimal;
public interface FareCalculator { FareQuote quote(BigDecimal distanceKm); }
