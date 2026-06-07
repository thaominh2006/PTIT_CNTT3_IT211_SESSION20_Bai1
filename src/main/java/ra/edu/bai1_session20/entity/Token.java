package ra.edu.bai1_session20.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "tokens")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_value", columnDefinition = "TEXT", nullable = false)
    private String tokenValue;

    @Column(name = "token_type")
    private String tokenType;

    private Boolean revoked = false;

    private Boolean expired = false;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;
}