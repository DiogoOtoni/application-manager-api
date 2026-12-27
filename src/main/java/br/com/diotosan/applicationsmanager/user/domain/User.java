package br.com.diotosan.applicationsmanager.user.domain;

import jakarta.persistence.*;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
        name = "users",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_users_email",
                columnNames = "email"
        )
)
public class User {

    public static final int FULL_NAME_MIN_LENGTH = 5;
    public static final int FULL_NAME_MAX_LENGTH = 50;
    private static final ZoneId ACCOUNT_ZONE = ZoneId.of("America/Sao_Paulo");
    private static final Duration RECOVERY_PERIOD = Duration.ofDays(90);

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = FULL_NAME_MAX_LENGTH)
    private String fullName;

    @Column(nullable = false, length = 128)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UserStatus status;

    @Column(name = "created_on", nullable = false, updatable = false)
    private LocalDate createdOn;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "deletion_requested_at")
    private Instant deletionRequestedAt;


    protected User(){}

    public User(String fullName, String email, String passwordHash){
        this.fullName = validateFullName(fullName);
        this.email = required(email, "email").strip().toLowerCase(Locale.ROOT);
        this.passwordHash = required(passwordHash, "passwordHash");
        this.status = UserStatus.ACTIVE;
        this.emailVerified = false;
    }

    public void changeFullName(String newFullName){
        requireActive();
        this.fullName = validateFullName(newFullName);
    }

    public void changePassword(String newPasswordHash){
        requireActive();
        this.passwordHash = required(newPasswordHash, "passwordHash");
    }

    public void verifyEmail(){
        requireActive();
        this.emailVerified = true;
    }

    public void requestDeletion(){
        requireActive();
        this.deletionRequestedAt = Instant.now();
        this.status = UserStatus.PENDING_DELETION;
    }

    public boolean canCancelDeletionAt(Instant now){
        return status == UserStatus.PENDING_DELETION && deletionRequestedAt != null
                && !now.isBefore(deletionRequestedAt)
                && now.isBefore(deletionRequestedAt.plus(RECOVERY_PERIOD));
    }

    public void cancelDeletion(){
        if(!canCancelDeletionAt(Instant.now())){
            throw new IllegalStateException("Deletion cannot be cancelled");
        }
        this.status = UserStatus.ACTIVE;
        this.deletionRequestedAt = null;
    }

    private void requireActive(){
        if(status != UserStatus.ACTIVE){
            throw new IllegalStateException("Account is not active");
        }
    }

    private static String required(String value, String field){
        if ( value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }

    @PrePersist
    private void onCreate(){
        Instant now = Instant.now();
        this.createdOn = LocalDate.ofInstant(now, ACCOUNT_ZONE);
        this.updatedAt = now;
    }

    @PreUpdate
    private void onUpdate(){
        this.updatedAt = Instant.now();
    }

    private static String validateFullName(String fullName){
        String normalized = required(fullName, "fullName").strip();
        if(normalized.length() < FULL_NAME_MIN_LENGTH ||
        normalized.length() > FULL_NAME_MAX_LENGTH){
            throw new IllegalArgumentException(
                    "Full name must contain between %d and %d characters".formatted(FULL_NAME_MIN_LENGTH, FULL_NAME_MAX_LENGTH)
            );
        }
        return normalized;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getDeletionRequestedAt() {
        return deletionRequestedAt;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }
}
