package br.com.diotosan.applicationsmanager.auth.config;

import br.com.diotosan.applicationsmanager.user.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class AuthenticationConfig {

    @Bean
    UserDetailsService userDetailsService(UserRepository users){
        return email -> {
            var credentials = users.findCredentialsByEmail(email)
                    .orElseThrow(
                            () -> new UsernameNotFoundException("Bad credentials")
                    );

            return User.withUsername(credentials.getId().toString())
                    .password(credentials.getPasswordHash())
                    .authorities(List.of())
                    .build();
        };
    }

    @Bean
    AuthenticationManager authenticationManager(
            UserDetailsService details,
            PasswordEncoder encoder
    ){
        var provider = new DaoAuthenticationProvider(details);

        provider.setPasswordEncoder(encoder);

        return new ProviderManager(provider);
    }
}
