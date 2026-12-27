package br.com.diotosan.applicationsmanager.user.service;

import br.com.diotosan.applicationsmanager.user.domain.User;
import br.com.diotosan.applicationsmanager.user.domain.UserStatus;
import br.com.diotosan.applicationsmanager.user.dto.RegisterUserRequest;
import br.com.diotosan.applicationsmanager.user.dto.UserResponse;
import br.com.diotosan.applicationsmanager.user.exception.EmailAlreadyExistsException;
import br.com.diotosan.applicationsmanager.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    private static final String FAKE_EMAIL = "diogo@example.com";
    private static final String FAKE_RAW_PASSWORD = "test-password";
    private static final String FAKE_HASH = "test-HASH";
    private static final String FAKE_NAME = "Diogo Otoni";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private RegisterUserRequest validRequest(){
        return new RegisterUserRequest(FAKE_NAME, FAKE_EMAIL, FAKE_RAW_PASSWORD);
    }

    @Test
    void shouldRejectRegistrationWhenEmailAlreadyExists() {
        RegisterUserRequest request = validRequest();

        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> userService.register(request));
        verify(userRepository).existsByEmail(request.email());
        verify(userRepository, never()).saveAndFlush(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldRegisterUserSucessfully(){
        RegisterUserRequest request = validRequest();

        when(userRepository.existsByEmail(FAKE_EMAIL)).thenReturn(false);
        when(passwordEncoder.encode(FAKE_RAW_PASSWORD)).thenReturn(FAKE_HASH);
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.register(request);

        assertEquals(UserStatus.ACTIVE, response.status());
        assertFalse(response.emailVerified());
        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void shouldEncodePasswordBeforeSaving(){
        RegisterUserRequest request = validRequest();

        when(userRepository.existsByEmail(FAKE_EMAIL)).thenReturn(false);
        when(passwordEncoder.encode(FAKE_RAW_PASSWORD)).thenReturn(FAKE_HASH);
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.register(request);


        InOrder order = inOrder(passwordEncoder, userRepository);
        ArgumentCaptor<User> capturedUser = ArgumentCaptor.forClass(User.class);

        order.verify(passwordEncoder).encode(FAKE_RAW_PASSWORD);
        order.verify(userRepository).saveAndFlush(capturedUser.capture());

        assertThat(capturedUser.getValue()).hasFieldOrPropertyWithValue("passwordHash", FAKE_HASH);
    }

    @Test
    void shouldReturnUserResponse(){
        RegisterUserRequest request = validRequest();

        User savedUser = new User("Diogo Silva", FAKE_EMAIL, FAKE_HASH);

        when(userRepository.existsByEmail(FAKE_EMAIL)).thenReturn(false);
        when(passwordEncoder.encode(FAKE_RAW_PASSWORD)).thenReturn(FAKE_HASH);
        when(userRepository.saveAndFlush(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.register(request);

        assertEquals("Diogo Silva", response.fullName());
        assertEquals(FAKE_EMAIL, response.email());
    }

    @Test
    void shouldCheckEmailUsingNormalizedValue(){
        RegisterUserRequest request = new RegisterUserRequest(
                "Diogo Otoni", "    Diogo@EXAMPLE.COM     ", FAKE_RAW_PASSWORD
        );

        when(userRepository.existsByEmail("diogo@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> userService.register(request));

        verify(userRepository).existsByEmail("diogo@example.com");
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldNotSaveUserWhenPasswordEncodingFails(){
        RegisterUserRequest request = validRequest();

        IllegalStateException failure = new IllegalStateException("Encoder unavailable");
        when(userRepository.existsByEmail(FAKE_EMAIL)).thenReturn(false);
        when(passwordEncoder.encode(FAKE_RAW_PASSWORD)).thenThrow(failure);

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> userService.register(request));

        assertSame(failure, thrown);
        verify(userRepository, never()).saveAndFlush(any());
    }



}
