package org.example.loginapp.services;

import org.example.loginapp.domain.UserEntity;
import org.example.loginapp.dto.UserRegisterRequest;
import org.example.loginapp.exceptions.EmailJaCadastradoException;
import org.example.loginapp.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserRegisterService {
    UserRepository userRepository;
    UserRegisterRequest userRegisterRequest;
    private final PasswordEncoder passwordEncoder;

    public UserRegisterService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserEntity saveUser(UserRegisterRequest userRegisterRequest){

        if (userRepository.findByUserEmail(userRegisterRequest.email()).isPresent()) {
            throw new EmailJaCadastradoException(userRegisterRequest.email());
        }

        UserEntity user = new UserEntity();
        user.setUserName(userRegisterRequest.name());
        user.setUserEmail(userRegisterRequest.email());
        user.setHashPassword(passwordEncoder.encode(userRegisterRequest.password()));
        user.setUserCpf(userRegisterRequest.cpf());

        return userRepository.save(user);

    }
}
