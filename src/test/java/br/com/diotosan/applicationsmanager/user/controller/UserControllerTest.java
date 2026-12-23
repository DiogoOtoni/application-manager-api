package br.com.diotosan.applicationsmanager.user.controller;

import br.com.diotosan.applicationsmanager.user.domain.UserStatus;
import br.com.diotosan.applicationsmanager.user.dto.RegisterUserRequest;
import br.com.diotosan.applicationsmanager.user.dto.UserResponse;
import br.com.diotosan.applicationsmanager.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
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
    void shouldRejectBlankFullName() throws Exception{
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
    void shouldRejectShortFullName() throws Exception{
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
    void shouldRejectShortPassword() throws Exception{
        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "fullName": "12345",
                                        "email": "diogo@example.com",
                                        "password": "test"
                                    }
                                """)
        ).andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectMissingPassword() throws Exception{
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
    void shouldRejectMalformedJson() throws Exception{
        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        
                                        "email": "diogo@example.com",
                                        "password": "test-password"
                                    }
                                """)
        ).andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }
}
