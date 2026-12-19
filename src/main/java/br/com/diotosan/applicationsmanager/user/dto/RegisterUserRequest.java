package br.com.diotosan.applicationsmanager.user.dto;


import br.com.diotosan.applicationsmanager.user.domain.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
        @NotBlank(message = "Full name is required")
        @Size(
                min = User.FULL_NAME_MIN_LENGTH,
                max = User.FULL_NAME_MAX_LENGTH,
                message = "Full name must contain between {min} and {max} characters"
        )
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 128)
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 128)
        String password
) {
}
