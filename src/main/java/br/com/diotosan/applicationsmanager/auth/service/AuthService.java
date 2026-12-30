package br.com.diotosan.applicationsmanager.auth.service;

import br.com.diotosan.applicationsmanager.auth.dto.LoginRequest;
import br.com.diotosan.applicationsmanager.user.domain.UserStatus;
import br.com.diotosan.applicationsmanager.user.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.util.UUID;

@Service
@Validated
public class AuthService {
    private final AuthenticationManager manager;
    private final UserRepository users;

    public AuthService(AuthenticationManager manager, UserRepository users){
        this.manager = manager;
        this.users = users;
    }

    public LoginResult login(@NotNull @Valid LoginRequest request){
        var attempt = UsernamePasswordAuthenticationToken
                .unauthenticated(request.email(), request.password());

        var verified = manager.authenticate(attempt);

        UUID id = UUID.fromString(verified.getName());

        var account = users.findById(id).orElseThrow(
                () -> new BadCredentialsException("Bad credentials")
        );

        if(account.getStatus() == UserStatus.ACTIVE){
            return  new LoginResult.Accepted(id);
        }
        if (account.canCancelDeletionAt(Instant.now())){
            return new LoginResult.ReactivationRequired(id);
        }
        throw new BadCredentialsException("Bad credentials");
    }

}
