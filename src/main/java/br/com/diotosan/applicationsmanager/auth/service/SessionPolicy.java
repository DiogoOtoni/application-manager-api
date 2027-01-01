package br.com.diotosan.applicationsmanager.auth.service;

import br.com.diotosan.applicationsmanager.auth.config.AuthProperties;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
public class SessionPolicy {

    private final AuthProperties properties;

    public SessionPolicy(AuthProperties properties){
        this.properties = properties;
    }

    public Instant sessionExpiresAt(Instant loginAt){
        return loginAt.plus(properties.sessionTtl());
    }

    public Optional<Instant> accessTokenExpiresAt(Instant now, Instant sessionExpiresAt){
        if(!now.isBefore(sessionExpiresAt)){
            return Optional.empty();
        }
        Instant candidate = now.plus(properties.accessTokenTtl());

        return Optional.of(
                candidate.isBefore(sessionExpiresAt) ? candidate : sessionExpiresAt
        );
    }
}
