package ra.edu.bai1_session20.repository;

import ra.edu.bai1_session20.entity.Token;
import ra.edu.bai1_session20.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByTokenValue(String tokenValue);

    List<Token> findByEmployeeAndRevokedFalseAndExpiredFalse(Employee employee);

    @Query("SELECT t FROM Token t WHERE t.employee = :employee AND t.revoked = false AND t.expired = false")
    List<Token> findAllValidTokensByEmployee(Employee employee);

    @Query("SELECT t FROM Token t WHERE t.tokenValue = :token AND t.revoked = false AND t.expired = false")
    Optional<Token> findValidTokenByValue(String token);
}