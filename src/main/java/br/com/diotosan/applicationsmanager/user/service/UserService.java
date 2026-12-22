package br.com.diotosan.applicationsmanager.user.service;

import br.com.diotosan.applicationsmanager.user.domain.User;
import br.com.diotosan.applicationsmanager.user.dto.RegisterUserRequest;
import br.com.diotosan.applicationsmanager.user.dto.UserResponse;
import br.com.diotosan.applicationsmanager.user.exception.EmailAlreadyExistsException;
import br.com.diotosan.applicationsmanager.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterUserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException();
        }

        String passwordHash = passwordEncoder.encode(request.password());

        User newUser = new User(request.fullName(), request.email(), passwordHash);

        User savedUser = userRepository.save(newUser);

        return UserResponse.from(savedUser);

    }
}
