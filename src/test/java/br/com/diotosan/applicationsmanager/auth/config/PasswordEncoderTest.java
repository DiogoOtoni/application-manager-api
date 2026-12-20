package br.com.diotosan.applicationsmanager.auth.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(PasswordConfig.class)
public class PasswordEncoderTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldEncodePassword(){
        String rawPassword = "ExamplePassword123";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    void shouldRejectIncorrectPassword(){
        String rawPassword = "ExamplePassword123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertFalse(passwordEncoder.matches("ExamplePassword122", encodedPassword));
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword(){
        String rawPassword = "ExamplePassword123";
        String encodedPassword1 = passwordEncoder.encode(rawPassword);
        assertNotNull(encodedPassword1);

        String encodedPassword2 = passwordEncoder.encode(rawPassword);
        assertNotNull(encodedPassword2);
        assertFalse(passwordEncoder.matches(encodedPassword1, encodedPassword2));

        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword1));
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword2));
    }

    @Test
    void shouldSupportSpecialCharacters(){
        String rawPassword = "EX@mp!ePássãss33";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    void shouldSupportPasswordWith128Characters(){
        String rawPassword = "A".repeat(128);
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    void shouldGenerateHashCompatibleWithDatabaseColumn(){
        String rawPassword = "A".repeat(128);
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertTrue(encodedPassword.length() < 256);
    }
}
