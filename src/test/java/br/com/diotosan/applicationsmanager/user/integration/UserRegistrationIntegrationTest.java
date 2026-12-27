package br.com.diotosan.applicationsmanager.user.integration;

import br.com.diotosan.applicationsmanager.user.domain.User;
import br.com.diotosan.applicationsmanager.user.domain.UserStatus;
import br.com.diotosan.applicationsmanager.user.dto.UserResponse;
import br.com.diotosan.applicationsmanager.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:registration_it;DB_CLOSE_ON_EXIT=FALSE")
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserRegistrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String PASSWORD = "test-password-only";
    private final String email = "user-" + UUID.randomUUID() + "@example.com";

    private ResultActions register(String inputEmail, String password) throws Exception {
        String body = """
                {
                    "fullName": "    Diogo Otoni     ",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(inputEmail, password);
        return mockMvc.perform(
                post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON).content(body)
        );
    }

    private int countUsers() {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class, email
        );
    }

    private String storedHash() {
        return jdbc.queryForObject(
                "SELECT password_hash FROM users WHERE email = ?",
                String.class, email
        );
    }

    @Test
    void shouldRegisterAndPersistUser() throws Exception {
        var response = register(
                "   " + email.toUpperCase(Locale.ROOT) + "    ", PASSWORD
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Diogo Otoni"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.emailVerified").value(false))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.passwordHash").doesNotHaveJsonPath());

        var saved = userRepository.findByEmail(email).orElseThrow();

        assertEquals("Diogo Otoni", saved.getFullName());
        assertEquals(1, countUsers());
        response.andExpect(jsonPath("$.id").value(saved.getId().toString()))
                .andExpect(jsonPath("$.createdOn").value(saved.getCreatedOn().toString()));

        String hash = storedHash();
        assertNotEquals(PASSWORD, hash);
        assertTrue(passwordEncoder.matches(PASSWORD, hash));
        assertFalse(passwordEncoder.matches("other-password", hash));
    }

    @Test
    void shouldRejectShortPasswordWithoutSaving() throws Exception {
        register(email, "abc")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("password"));
        assertEquals(0, countUsers());
    }

    @Test
    void shouldRejectDuplicateWithoutChangingOriginalAccount() throws Exception {
        register(email, PASSWORD).andExpect(status().isCreated());
        var original = userRepository.findByEmail(email).orElseThrow();
        String originalHash = storedHash();

        register(email.toUpperCase(Locale.ROOT), "another-password")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));

        assertEquals(1, countUsers());

        var current = userRepository.findByEmail(email).orElseThrow();

        assertEquals(original.getId(), current.getId());
        assertEquals(originalHash, storedHash());
    }

    @Test
    void shouldCheateOnlyOneAccountForConcurrentRequests() throws Exception {
        var start = new CyclicBarrier(2);

        Callable<Integer> attempt = () -> {
            start.await(5, TimeUnit.SECONDS);
            var result = register(email, PASSWORD);

            int code = result.andReturn().getResponse().getStatus();

            if (code == 409) {
                result.andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
            }
            return code;
        };

        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(attempt);
            var second = pool.submit(attempt);
            var statuses = List.of(
                    first.get(15, TimeUnit.SECONDS),
                    second.get(15, TimeUnit.SECONDS)
            ).stream().sorted().toList();
            assertEquals(List.of(201, 409), statuses);
        }
        assertEquals(1, countUsers());
    }

    @Test
    void shouldKeepEmailReservedDuringPendingDeletion() throws Exception {

        register(email, PASSWORD).andExpect(status().isCreated());

        User originalUser = userRepository.findByEmail(email).orElseThrow();

        UUID originalId = originalUser.getId();

        assertNotNull(originalId);

        originalUser.requestDeletion();

        userRepository.saveAndFlush(originalUser);

        User pendingUser = userRepository.findByEmail(email).orElseThrow();

        assertEquals(UserStatus.PENDING_DELETION, pendingUser.getStatus());
        assertNotNull(pendingUser.getDeletionRequestedAt());

        var result = register(email, PASSWORD);

        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));

        assertEquals(1, countUsers());

        User currentUser = userRepository.findByEmail(email).orElseThrow();

        assertEquals(originalId, currentUser.getId());
        assertEquals(UserStatus.PENDING_DELETION, currentUser.getStatus());
        assertEquals(pendingUser.getDeletionRequestedAt(), currentUser.getDeletionRequestedAt());
    }

}
