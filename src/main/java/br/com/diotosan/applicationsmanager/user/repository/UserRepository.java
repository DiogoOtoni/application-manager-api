package br.com.diotosan.applicationsmanager.user.repository;

import br.com.diotosan.applicationsmanager.user.domain.User;
import br.com.diotosan.applicationsmanager.user.domain.UserStatus;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
//    List<User> findByStatus(UserStatus status);
//    long countByStatus(UserStatus status);
//    List<User> findByCreatedOnAfter(LocalDate date);
//    List<User> findByFullNameContainingIgnoreCase(String name);
//    List<User> findByStatusAndDeletionRequestedAtBefore(UserStatus status, Instant date);

    interface LoginCredentials{
        UUID getId();
        String getPasswordHash();
    }
    Optional<LoginCredentials> findCredentialsByEmail(String email);
}
