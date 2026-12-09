package easyride.application;

import easyride.domain.Trip;

/** Observer pattern: notified after a trip change has been saved. */
@FunctionalInterface
public interface TripObserver { void tripChanged(Trip trip); }
