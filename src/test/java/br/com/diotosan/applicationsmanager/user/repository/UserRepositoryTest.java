package br.com.diotosan.applicationsmanager.user.repository;

import br.com.diotosan.applicationsmanager.user.domain.User;
import br.com.diotosan.applicationsmanager.user.domain.UserStatus;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldFindUserByEmail(){
        User user = new User("Diogo Otoni", "diogo@example.com", "test-pass");
        User saved = repository.saveAndFlush(user);
        entityManager.clear();
        User found = repository.findByEmail("diogo@example.com").orElseThrow();

        assertNotNull(saved.getId());
        assertEquals(saved.getId(), found.getId());
        assertEquals("Diogo Otoni", found.getFullName());
    }

    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist(){
        Optional<User> found = repository.findByEmail("didi@example.com");
        entityManager.clear();
        assertTrue(found.isEmpty());
    }

    @Test
    void shouldCheckWhetherEmailExists(){
        Optional<User> found = repository.findByEmail("didi@example.com");
        assertTrue(found.isEmpty());
        User user = new User("Diogo Otoni", "didi@example.com", "test-pass");
        User saved = repository.saveAndFlush(user);
        entityManager.clear();
        assertEquals("didi@example.com", saved.getEmail());
    }

    @Test
    void shouldNotAllowDuplicatedEmails(){
        User user1 = new User("Diogo Otoni 1", "didi@example.com", "test-pass1");
        User user2 = new User("Diogo Otoni 2", "didi@example.com", "test-pass2");
        User saved1 = repository.saveAndFlush(user1);
        assertThrows(DataIntegrityViolationException.class, () -> repository.saveAndFlush(user2));
    }

    @Test
    void shouldUpdateUserFullName(){
        User user = new User("Diogo Otoni 1", "didi@example.com", "test-pass1");
        User saved = repository.saveAndFlush(user);
        saved.changeFullName("Diogao");
        repository.flush();
        entityManager.clear();

        assertEquals("Diogao", repository.findById(saved.getId()).orElseThrow().getFullName());
    }

    @Test
    void shouldPersistDeletionRequest(){
        User user = new User("Diogo Otoni 1", "didi@example.com", "test-pass1");
        User saved = repository.saveAndFlush(user);
        saved.requestDeletion();
        entityManager.flush();
        entityManager.clear();
        User found = repository.findByEmail("didi@example.com").orElseThrow();

        assertEquals(UserStatus.PENDING_DELETION, found.getStatus());
        assertNotNull(found.getDeletionRequestedAt());
        assertEquals("didi@example.com", found.getEmail());
    }

}
