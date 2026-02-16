package com.example.identity.repository;

import com.example.identity.model.constants.Role;
import com.example.identity.model.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldGeneratePrefixedId() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("password123");
        user.setRole(Role.ADMIN);

        User saved = userRepository.save(user);

        assertThat(saved.getId()).startsWith("USR-");
        assertThat(saved.getId()).hasSize(21);
    }
}

