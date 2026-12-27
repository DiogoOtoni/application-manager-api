package br.com.diotosan.applicationsmanager.user.service;

import br.com.diotosan.applicationsmanager.user.domain.User;
import br.com.diotosan.applicationsmanager.user.dto.RegisterUserRequest;
import br.com.diotosan.applicationsmanager.user.dto.UserResponse;
import br.com.diotosan.applicationsmanager.user.exception.EmailAlreadyExistsException;
import br.com.diotosan.applicationsmanager.user.repository.UserRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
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

        try {
            User savedUser = userRepository.saveAndFlush(newUser);
            return UserResponse.from(savedUser);
        }catch (DataIntegrityViolationException ex){
            if (isEmailConflict(ex)){
                throw new EmailAlreadyExistsException(ex);
            }
            throw ex;
        }
    }

    private boolean isEmailConflict(DataIntegrityViolationException ex){
        if(!(ex.getCause() instanceof ConstraintViolationException violation) || violation.getKind()
        != ConstraintViolationException.ConstraintKind.UNIQUE){
            return false;
        }
        String name = violation.getConstraintName();

        if(name == null){
            return false;
        }

        String constraint = name.split(" ", 2)[0];

        return "UK_USERS_EMAIL".equalsIgnoreCase(constraint) || "PUBLIC.UK_USERS_EMAIL".equalsIgnoreCase(constraint);
    }
}
