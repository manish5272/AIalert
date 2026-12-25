package com.aialert;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Spring Security's built-in login page protects every URL and uses this to find users
    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return name -> users.findByUsername(name)
            .map(u -> User.withUsername(u.getUsername()).password(u.getPassword()).roles("USER").build())
            .orElseThrow(() -> new UsernameNotFoundException(name));
    }

    // Creates the first account from environment variables
    @Bean
    CommandLineRunner createAdmin(UserRepository users, PasswordEncoder encoder,
            @Value("${ADMIN_USER}") String name, @Value("${ADMIN_PASSWORD}") String password) {
        return args -> {
            if (users.findByUsername(name).isEmpty()) {
                users.save(new AppUser(name, encoder.encode(password)));
            }
        };
    }
}
