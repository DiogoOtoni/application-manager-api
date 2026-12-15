package br.com.diotosan.applicationsmanager.user.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class User {

    private UUID id;
    private String fullName;
    private String email;
    private String passwordHash;
    private UserRole role;
    private UserStatus status;
    private LocalDate createdOn;
    private Instant updatedAt;

}
