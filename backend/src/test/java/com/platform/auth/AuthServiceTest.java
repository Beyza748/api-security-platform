package com.platform.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.platform.auth.dto.AuthResponse;
import com.platform.auth.dto.LoginRequest;
import com.platform.auth.dto.RegisterRequest;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Rol belirtilmeden kayıt yapıldığında varsayılan ANALYST atanır")
    void register_whenRoleIsNull_defaultsToAnalyst()
    {
        var request = new RegisterRequest("ali@example.com", "12345678", "Ali Veli");

        when(userRepository.existsByEmail("ali@example.com")).thenReturn(false);
        when(passwordEncoder.encode("12345678")).thenReturn("hashed-pw");
        when(userRepository.save(any(User.class))).thenAnswer(inv ->
        {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");
        when(userRepository.count()).thenReturn(1L);

        AuthResponse response = authService.register(request);

        assertThat(response.role()).isEqualTo(Role.ANALYST);
        assertThat(response.email()).isEqualTo("ali@example.com");
        assertThat(response.accessToken()).isEqualTo("jwt-token");
    }

    @Test
    @DisplayName("Aynı e-posta ile ikinci kayıt denemesinde 409 Conflict döner")
    void register_whenEmailExists_throwsConflict()
    {
        var request = new RegisterRequest("ali@example.com", "12345678", "Ali Veli");

        when(userRepository.existsByEmail("ali@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("Yanlış şifre ile giriş denemesinde 401 Unauthorized döner")
    void login_whenPasswordIsWrong_throwsUnauthorized()
    {
        User user = User.builder()
                .id(1L)
                .email("ali@example.com")
                .passwordHash("hashed-pw")
                .fullName("Ali Veli")
                .role(Role.ADMIN)
                .active(true)
                .build();

        when(userRepository.findByEmail("ali@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-pw", "hashed-pw")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("ali@example.com",  "wrong-pw")))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
