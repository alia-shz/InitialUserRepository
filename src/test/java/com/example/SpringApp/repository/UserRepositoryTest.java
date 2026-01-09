package com.example.SpringApp.repository;

import com.example.SpringApp.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void testSaveAndFindById() {
        User user = User.builder()
                .name("Alice")
                .email("alice@example.com")
                .password("encoded-password")
                .role("ROLE_USER")
                .build();
        User saved = userRepository.save(user);

        Optional<User> found = userRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Alice");
    }

    @Test
    void testFindByEmail() {
        User user = User.builder()
                .name("Bob")
                .email("bob@example.com")
                .password("encoded-password")
                .role("ROLE_USER")
                .build();
        userRepository.save(user);

        Optional<User> found = userRepository.findByEmail("bob@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Bob");
    }
}
