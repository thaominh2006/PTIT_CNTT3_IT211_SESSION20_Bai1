package ra.edu.bai1_session20.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}