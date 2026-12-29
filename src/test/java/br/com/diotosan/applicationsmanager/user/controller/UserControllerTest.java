package br.com.diotosan.applicationsmanager.user.controller;

import br.com.diotosan.applicationsmanager.auth.config.SecurityConfig;
import br.com.diotosan.applicationsmanager.user.domain.UserStatus;
import br.com.diotosan.applicationsmanager.user.dto.RegisterUserRequest;
import br.com.diotosan.applicationsmanager.user.dto.UserResponse;
import br.com.diotosan.applicationsmanager.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import br.com.diotosan.applicationsmanager.user.exception.EmailAlreadyExistsException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.converter.HttpMessageNotReadableException;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldRejectInvalidEmail() throws Exception {
        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "fullName": "Diogo Otoni",
                                        "email": "invalid",
                                        "password": "Test-password"
                                    }
                                """)
        ).andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @Test
    void shouldRegisterUser() throws Exception {
        var request = new RegisterUserRequest(
                "Diogo Otoni",
                "diogo@example.com",
                "test-password"
        );
        var response = new UserResponse(UUID.randomUUID(),
                "Diogo Otoni",
                "diogo@example.com",
                UserStatus.ACTIVE,
                false,
                LocalDate.of(2026, 12, 22)
        );

        when(userService.register(request)).thenReturn(response);

        mockMvc.perform(
                        post("/api/v1/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                                "fullName": "Diogo Otoni",
                                                "email": "diogo@example.com",
                                                "password": "test-password"
                                            }
                                        """)
                ).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.id().toString()))
                .andExpect(jsonPath("$.email").value("diogo@example.com"))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.passwordHash").doesNotHaveJsonPath());

        verify(userService).register(request);

    }

    @Test
    void shouldRejectBlankFullName() throws Exception {
        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "fullName": " ",
                                        "email": "diogo@example.com",
                                        "password": "test-password"
                                    }
                                """)
        ).andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectShortFullName() throws Exception {
        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "fullName": "1234",
                                        "email": "diogo@example.com",
                                        "password": "test-password"
                                    }
                                """)
        ).andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }


    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void shouldRejectShortPassword(CapturedOutput output) throws Exception {
        var result = mockMvc.perform(
                        post("/api/v1/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                                "fullName": "12345",
                                                "email": "diogo@example.com",
                                                "password": "test"
                                            }
                                        """)
                ).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("password"))
                .andExpect(jsonPath("$.errors[0].code").value("Size"))
                .andReturn();

        assertFalse(result.getResponse()
                .getContentAsString()
                .contains("test"));

        assertFalse(output.getAll().contains("test"));


        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectMissingPassword() throws Exception {
        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "fullName": "Diogo Otoni",
                                        "email": "diogo@example.com",
                                        "password": " "
                                    }
                                """)
        ).andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectMissingFullName() throws Exception {
        var result = mockMvc.perform(
                        post("/api/v1/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                                "email": "diogo@example.com",
                                                "password": "test-password"
                                            }
                                        """)
                ).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("fullName"))
                .andExpect(jsonPath("$.errors[0].code").value("NotBlank"))
                .andReturn();

        var error = assertInstanceOf(
                MethodArgumentNotValidException.class, result.getResolvedException()
        );

        assertTrue(
                error.getBindingResult().hasFieldErrors("fullName")
        );

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        var result = mockMvc.perform(
                        post("/api/v1/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                                "fullName":"Diogo Otoni"
                                                "email": "diogo@example.com",
                                                "password": "test-password"
                                            }
                                        """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST_BODY"))
                .andExpect(jsonPath("$.errors").doesNotHaveJsonPath())
                .andReturn();
        assertInstanceOf(HttpMessageNotReadableException.class, result.getResolvedException());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {
        var request = new RegisterUserRequest("Diogo Otoni", "diogo@example.com", "1234567890");
        when(userService.register(request))
                .thenThrow(new EmailAlreadyExistsException());

        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                    {
                                        "fullName":"Diogo Otoni",
                                        "email": "diogo@example.com",
                                        "password": "1234567890"
                                    }
                                """
                        )
        ).andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
        verify(userService).register(request);
    }
}
