package com.auth_service.service;

import com.auth_service.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private UserRepository userRepository;

    public String getEmailByUserId(Long userId){
        String email=userRepository.findEmailById(userId);
        return email;
    }

}
