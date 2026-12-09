package easyride.port;

import easyride.domain.Payment;
import java.util.List;
public interface PaymentRepository {
    void addPayment(Payment payment);
    List<Payment> payments();
}
