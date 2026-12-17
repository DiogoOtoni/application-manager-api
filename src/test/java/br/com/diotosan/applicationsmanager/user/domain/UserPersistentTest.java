package br.com.diotosan.applicationsmanager.user.domain;

import br.com.diotosan.applicationsmanager.user.User;
import br.com.diotosan.applicationsmanager.user.UserStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserPersistentTest {

    @PersistenceContext
    private EntityManager em;

    @Test
    void storesAndRealoadsTheUser(){
        User user = new User("Diogo teste 1", "diogo1@email.com", "test-hash");

        em.persist(user);
        em.flush();

        assertNotNull(user.getId());
        assertNotNull(user.getUpdatedAt());
        assertEquals(user.getUpdatedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate(), user.getCreatedOn());

        em.clear();

        User loaded = em.find(User.class, user.getId());
        assertEquals(UserStatus.ACTIVE, loaded.getStatus());
        assertEquals(user.getCreatedOn(), loaded.getCreatedOn());


        loaded.changeFullName("Diogo Otoni");
        loaded.changePassword("another-test");
        Instant beforeUpdate = Instant.now();
        em.flush();
        assertFalse(loaded.getUpdatedAt().isBefore(beforeUpdate));
        em.clear();

        User updated = em.find(User.class, user.getId());
        assertEquals("Diogo Otoni", updated.getFullName());
        assertEquals(user.getCreatedOn(), updated.getCreatedOn());
        Object hash = em.createNativeQuery("select password_hash from users where id = ?1")
                .setParameter(1, user.getId()).getSingleResult();
        assertEquals("another-test", hash);

    }

    @Test
    void rejectsDuplicateEmail(){
        em.persist(new User("Diogo teste 1", "diogo1@email.com", "test-hash"));
        em.flush();
        assertThrows(PersistenceException.class, () -> {
            em.persist(new User("Diogo Otoni", " DIOGO1@email.com", "test-hash"));
            em.flush();
        });
    }


}
