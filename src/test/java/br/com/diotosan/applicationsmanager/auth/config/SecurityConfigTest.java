package br.com.diotosan.applicationsmanager.auth.config;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.web.servlet.MockMvc;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SecurityConfigTest.ProbeController.class)
@Import({SecurityConfig.class, SecurityConfigTest.ProbeController.class})
public class SecurityConfigTest {

    public static final String PROBE = "/api/v1/users/probe";

    @Autowired
    private MockMvc mockMvc;

    @TestComponent
    @RestController
    static class ProbeController{
        @PostMapping(PROBE)
        String probe(){
            return "ok";
        }
    }

    @Test
    void shouldRequireAuthenticationForGetUsers() throws Exception{
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectAnonymousPostEvenWithCsrf() throws Exception{
        mockMvc.perform(post(PROBE).with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void shouldRejectAuthenticatedPostWithoutCsrf() throws Exception{
        mockMvc.perform(post(PROBE))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void shouldAllowAuthenticatedPostWithCsrf() throws Exception{
        mockMvc.perform(post(PROBE).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
    }

}
