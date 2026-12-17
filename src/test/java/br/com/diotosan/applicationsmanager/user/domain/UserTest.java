package br.com.diotosan.applicationsmanager.user.domain;

import br.com.diotosan.applicationsmanager.user.User;
import br.com.diotosan.applicationsmanager.user.UserStatus;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private final User user = new User("Diogo teste 1", "diogo1@email.com", "test-hash");

    @Test
    void createsAnActiveUser(){
        assertEquals(UserStatus.ACTIVE, user.getStatus());
        assertEquals("diogo1@email.com", user.getEmail());
        assertFalse(user.isEmailVerified());
        assertNull(user.getDeletionRequestedAt());
    }

    @Test
    void changesNameAndVerifiesEmail(){
        user.changeFullName("Diogo Otoni  ");
        user.verifyEmail();
        assertEquals("Diogo Otoni", user.getFullName());
        assertTrue(user.isEmailVerified());
    }

    @Test
    void rejectBlankValues(){
        assertThrows(IllegalArgumentException.class, () -> user.changeFullName("     "));
        assertThrows(IllegalArgumentException.class, () -> user.changePassword(""));
        assertEquals("Diogo teste 1", user.getFullName());
    }

    @Test
    void cannotCancelWithoutARequest(){
        assertThrows(IllegalStateException.class, user::cancelDeletion);
    }

    @Test
    void repeatedRequestsDoNotExtendTheDeadLine(){
        user.requestDeletion();
        Instant first = user.getDeletionRequestedAt();
        assertEquals(UserStatus.PENDING_DELETION, user.getStatus());
        assertThrows(IllegalStateException.class, user::requestDeletion);
        assertEquals(first, user.getDeletionRequestedAt());
    }

    @Test
    void recoveryWindowExcludesItsUpperBound(){
        user.requestDeletion();
        Instant limit = user.getDeletionRequestedAt().plus(Duration.ofDays(90));
        assertTrue(user.canCancelDeletionAt(limit.minusNanos(1)));
        assertFalse(user.canCancelDeletionAt(limit));
        assertFalse(user.canCancelDeletionAt(limit.plusSeconds(1)));
    }

    @Test
    void cancellationRestoreBothFields(){
        user.requestDeletion();
        assertThrows(IllegalStateException.class, user::verifyEmail);
        user.cancelDeletion();
        assertEquals(UserStatus.ACTIVE, user.getStatus());
        assertNull(user.getDeletionRequestedAt());
    }


}
