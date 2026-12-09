package easyride.port;

import easyride.auth.StoredOperator;
import java.util.Optional;
public interface OperatorRepository {
    Optional<StoredOperator> firstOperator();
    Optional<StoredOperator> operator(String username);
    void addOperator(StoredOperator operator);
}
