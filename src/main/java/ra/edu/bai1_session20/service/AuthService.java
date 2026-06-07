package ra.edu.bai1_session20.service;

import ra.edu.bai1_session20.dto.LoginRequest;
import ra.edu.bai1_session20.dto.LoginResponse;
import ra.edu.bai1_session20.entity.Employee;
import ra.edu.bai1_session20.entity.Token;
import ra.edu.bai1_session20.repository.EmployeeRepository;
import ra.edu.bai1_session20.repository.TokenRepository;
import ra.edu.bai1_session20.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            Employee employee = employeeRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new RuntimeException("Employee not found"));

            String accessToken = tokenProvider.generateAccessToken(authentication, employee);
            String refreshToken = tokenProvider.generateRefreshToken(employee);

            Token accessTokenEntity = new Token();
            accessTokenEntity.setTokenValue(accessToken);
            accessTokenEntity.setTokenType("ACCESS");
            accessTokenEntity.setEmployee(employee);
            accessTokenEntity.setRevoked(false);
            accessTokenEntity.setExpired(false);
            accessTokenEntity.setExpiresAt(LocalDateTime.now().plusMinutes(15));

            Token refreshTokenEntity = new Token();
            refreshTokenEntity.setTokenValue(refreshToken);
            refreshTokenEntity.setTokenType("REFRESH");
            refreshTokenEntity.setEmployee(employee);
            refreshTokenEntity.setRevoked(false);
            refreshTokenEntity.setExpired(false);
            refreshTokenEntity.setExpiresAt(LocalDateTime.now().plusDays(7));

            tokenRepository.save(accessTokenEntity);
            tokenRepository.save(refreshTokenEntity);

            log.info("User {} logged in successfully", request.getUsername());

            return new LoginResponse(accessToken, refreshToken, "Bearer", 900000L);
        } catch (BadCredentialsException e) {
            throw new RuntimeException("Invalid username or password");
        }
    }

    @Transactional
    public LoginResponse refreshToken(String refreshTokenValue) {
        Token token = tokenRepository.findValidTokenByValue(refreshTokenValue)
                .orElseThrow(() -> new RuntimeException("Invalid or expired refresh token"));

        if (!tokenProvider.validateToken(refreshTokenValue)) {
            throw new RuntimeException("Invalid refresh token");
        }

        if (tokenProvider.isTokenExpired(refreshTokenValue)) {
            token.setExpired(true);
            tokenRepository.save(token);
            throw new RuntimeException("Refresh token has expired");
        }

        Employee employee = token.getEmployee();

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                employee.getUsername(), null,
                employee.getRoles().stream()
                        .map(role -> new org.springframework.security.core.authority.SimpleGrantedAuthority(role.getName()))
                        .collect(Collectors.toList())
        );

        String newAccessToken = tokenProvider.generateAccessToken(authentication, employee);

        Token newAccessTokenEntity = new Token();
        newAccessTokenEntity.setTokenValue(newAccessToken);
        newAccessTokenEntity.setTokenType("ACCESS");
        newAccessTokenEntity.setEmployee(employee);
        newAccessTokenEntity.setRevoked(false);
        newAccessTokenEntity.setExpired(false);
        newAccessTokenEntity.setExpiresAt(LocalDateTime.now().plusMinutes(15));

        tokenRepository.save(newAccessTokenEntity);

        log.info("New access token generated for user: {}", employee.getUsername());

        return new LoginResponse(newAccessToken, refreshTokenValue, "Bearer", 900000L);
    }

    @Transactional
    public void logout(String username) {
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        List<Token> validTokens = tokenRepository.findAllValidTokensByEmployee(employee);

        validTokens.forEach(token -> {
            token.setRevoked(true);
            token.setExpired(true);
            log.info("Revoked token ID: {}", token.getId());
        });

        tokenRepository.saveAll(validTokens);

        SecurityContextHolder.clearContext();

        log.info("User {} logged out successfully, revoked {} tokens",
                username, validTokens.size());
    }
}