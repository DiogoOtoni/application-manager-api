package br.com.diotosan.applicationsmanager.auth.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class SessionPolicyTest {

    @Autowired
    private SessionPolicy policy;

    private final Instant login = Instant.parse("2026-12-30T09:00:00Z");

    private final Instant end = Instant.parse("2026-12-30T15:00:00Z");

    @Test
    void shouldEndSessionAfterSixHours(){
        assertEquals(end, policy.sessionExpiresAt(login));
    }

    @Test
    void shouldIssueFifteenMinuteToken(){
        assertEquals(Instant.parse("2026-12-30T09:15:00Z"),
                policy.accessTokenExpiresAt(login, end).orElseThrow());
    }

    @Test
    void shouldAllowRenewalAfterHoursWithoutActivity(){
        var now = Instant.parse("2026-12-30T13:00:00Z");

        assertEquals(Instant.parse("2026-12-30T13:15:00Z"),
                policy.accessTokenExpiresAt(now, end).orElseThrow());
    }

    @Test
    void shouldLimitLastTokenToSessionEnd(){
        var now = Instant.parse("2026-12-30T14:55:00Z");

        assertEquals(end, policy.accessTokenExpiresAt(now, end).orElseThrow());
    }

    @Test
    void shouldRejectRenewalAtOrAfterSessionEnd(){
        assertTrue(policy.accessTokenExpiresAt(end, end).isEmpty());
        assertTrue(policy.accessTokenExpiresAt(end.plusSeconds(1), end).isEmpty());
    }



}
