package com.example.SpringApp.service;

import com.example.SpringApp.entity.User;
import com.example.SpringApp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = User.builder()
                .id(1L)
                .name("Alice")
                .email("alice@example.com")
                .password("encoded-password")
                .role("ROLE_USER")
                .build();

        user2 = User.builder()
                .id(2L)
                .name("Bob")
                .email("bob@example.com")
                .password("encoded-password")
                .role("ROLE_USER")
                .build();
    }

    @Test
    void testCreateUser() {
        User user = User.builder()
                .name("Charlie")
                .email("charlie@example.com")
                .password("plain-password")
                .role("ROLE_USER")
                .build();

        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.createUser(user);

        assertNotNull(saved);
        assertEquals("encoded-password", saved.getPassword());
        verify(passwordEncoder).encode("plain-password");
        verify(userRepository).save(user);
    }

    @Test
    void testGetUserById_Found() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));

        User found = userService.getUserById(1L);

        assertNotNull(found);
        assertEquals("Alice", found.getName());
    }

    @Test
    void testGetUserById_NotFound() {
        when(userRepository.findById(3L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.getUserById(3L));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void testGetAllUsers() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

        List<User> users = userService.getAllUsers();

        assertEquals(2, users.size());
        assertEquals("Alice", users.get(0).getName());
        assertEquals("Bob", users.get(1).getName());
    }

    @Test
    void testUpdateUser() {
        User updatedInfo = User.builder()
                .name("Alice Updated")
                .email("alice.new@example.com")
                .password("new-password")
                .role("ROLE_ADMIN")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-new-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User updated = userService.updateUser(1L, updatedInfo);

        assertEquals("Alice Updated", updated.getName());
        assertEquals("alice.new@example.com", updated.getEmail());
        assertEquals("encoded-new-password", updated.getPassword());
        assertEquals("ROLE_ADMIN", updated.getRole());

        verify(passwordEncoder).encode("new-password");
        verify(userRepository).save(user1);
    }

    @Test
    void testDeleteUser() {
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }
}
