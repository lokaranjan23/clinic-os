package com.auth_service.service;

import com.auth_service.entity.User;
import com.auth_service.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;


@Service
public class CustomerUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomerUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String userEmail) throws UsernameNotFoundException {
        Optional<User> optionalUserInfo = userRepository.findByEmail(userEmail);
        if (optionalUserInfo.isPresent()) {
            return new org.springframework.security.core.userdetails.User(
                    optionalUserInfo.get().getEmail(), optionalUserInfo.get().getPassword(),
                    Collections.singleton(new SimpleGrantedAuthority
                            (optionalUserInfo.get().getRole().name())));
        }

    throw new UsernameNotFoundException("User with email:"+userEmail+" not found");
    }
}