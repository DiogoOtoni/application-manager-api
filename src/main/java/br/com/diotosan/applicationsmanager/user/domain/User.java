package br.com.diotosan.applicationsmanager.models;

import java.time.Instant;
import java.util.UUID;

public class User {

    private UUID idUser;
    private String fullName;
    private String email;
    private String passwordHash;
    private UserRole role;
    private UserStatus status;
    private Instant createdAt;
    private Instant updatedAt;

}
