package com.example.SecTokens.service;

import com.example.SecTokens.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public void removeAllUsers(){
        userRepository.deleteAll();
    }
}
