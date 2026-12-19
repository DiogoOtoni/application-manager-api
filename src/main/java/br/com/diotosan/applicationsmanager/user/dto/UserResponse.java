package br.com.diotosan.applicationsmanager.user.dto;

import br.com.diotosan.applicationsmanager.user.domain.User;
import br.com.diotosan.applicationsmanager.user.domain.UserStatus;

import java.time.LocalDate;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String fullName,
    String email,
    UserStatus status,
    boolean emailVerified,
    LocalDate createdOn
) {

    public static UserResponse from(User user){
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getStatus(),
                user.isEmailVerified(),
                user.getCreatedOn()
        );
    }
}
