package easyride.port;

import easyride.domain.Customer;
import java.util.List;
import java.util.Optional;
public interface CustomerRepository {
    List<Customer> customers();
    Optional<Customer> customer(String id);
    void addCustomer(Customer customer);
}
