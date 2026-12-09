package easyride.port;

/** A transaction-scoped aggregate of narrow persistence ports. Never retain it after the callback. */
public interface Store extends CustomerRepository, DriverRepository, TripRepository, PaymentRepository, OperatorRepository {}
