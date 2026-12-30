package br.com.diotosan.applicationsmanager.auth.service;

import br.com.diotosan.applicationsmanager.auth.dto.LoginRequest;
import br.com.diotosan.applicationsmanager.user.domain.User;
import br.com.diotosan.applicationsmanager.user.domain.UserStatus;
import br.com.diotosan.applicationsmanager.user.repository.UserRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        properties = "spring.datasource.url=jdbc:h2:mem:login_it;DB_CLOSE_ON_EXIT=FALSE"
)
@ActiveProfiles("test")
public class AuthServiceIntegrationTest {
    private static final String PASSWORD = "test-password-only";
    private final String email = "login-" + UUID.randomUUID() + "@example.com";

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JdbcTemplate jdbc;

    private User createUser(){
        return users.saveAndFlush(
                new User(
                        "Diogo Otoni",
                        email, encoder.encode(PASSWORD)
                )
        );
    }

    private User pendingUser(){
        var user = createUser();
        user.requestDeletion();
        return users.saveAndFlush(user);
    }

    @Test
    void shouldAcceptActiveAccount(){
        var user = createUser();

        var request = new LoginRequest(
                "  " + email.toUpperCase(Locale.ROOT) + "  ",
                PASSWORD
        );

        assertEquals(
                new LoginResult.Accepted(user.getId()),
                authService.login(request)
        );
    }

    @Test
    void shouldRejectUnknownEmail(){
        assertThrows(
                BadCredentialsException.class, () ->
                        authService.login(new LoginRequest(email, PASSWORD))
        );
    }

    @Test
    void shouldRejectPasswordWithExtraSpace(){
        createUser();
        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(new LoginRequest(email, PASSWORD + "   "))
        );
    }

    @Test
    void shouldRequireConfirmationWithoutReactivating(){
        var user = pendingUser();

        var result = authService.login(new LoginRequest(email, PASSWORD));

        assertEquals(new LoginResult.ReactivationRequired(user.getId()), result);

        var current = users.findById(user.getId()).orElseThrow();

        assertEquals(UserStatus.PENDING_DELETION, current.getStatus());

        assertNotNull(current.getDeletionRequestedAt());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }


    @Test
    void shouldNotRevealPendingDeletionWithWrongPassword(){
        pendingUser();

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest(email, "wrong-password"))
        );
    }

    @Test
    void shouldRejectExpiredRecovery(){
        var user = pendingUser();

        int updated = jdbc.update(
                """
                        UPDATE users
                        SET deletion_requested_at = ? 
                        WHERE id = ?
                        """,
                Timestamp.from(Instant.now().minus(Duration.ofDays(91))), user.getId()
        );

        assertEquals(1, updated);

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(new LoginRequest(email, PASSWORD))
        );
    }

    @Test
    void shoudRejectMalformedEmail(){
        assertThrows(
                ConstraintViolationException.class,
                () -> authService.login(new LoginRequest("invalid", PASSWORD))
        );
    }





}
