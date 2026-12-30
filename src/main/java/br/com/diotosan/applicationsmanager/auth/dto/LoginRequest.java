package br.com.diotosan.applicationsmanager.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record LoginRequest(
        @NotBlank
        @Email
        @Size(max = 128)
        String email,

        @NotBlank
        @Size(min = 8, max = 128)
        String password
) {
    public LoginRequest{
        if (email!= null){
            email = email.strip().toLowerCase(Locale.ROOT);
        }
    }

    @Override
    public String toString(){
        return "LoginRequest[redacted]";
    }
}
