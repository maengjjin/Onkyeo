package com.onkyeo.infrastructure.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    // TODO: UserRepository 포트 구현 후 주입
    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        return new User(userId, "", List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}