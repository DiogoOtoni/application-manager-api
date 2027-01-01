package br.com.diotosan.applicationsmanager.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("app.auth")
public record AuthProperties(
        Duration sessionTtl, Duration accessTokenTtl
) {
    public AuthProperties{
        if(sessionTtl == null
        || !sessionTtl.isPositive()
        || accessTokenTtl == null
        || !accessTokenTtl.isPositive()
        || accessTokenTtl.compareTo(sessionTtl) > 0){

            throw new IllegalArgumentException("Invalid authentication lifetimes");
        }
    }
}
