package com.example.SpringApp.controller;

import com.example.SpringApp.config.SecurityConfig;
import com.example.SpringApp.dto.UserDTO;
import com.example.SpringApp.entity.User;
import com.example.SpringApp.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "username", roles={"ADMIN"})
    void testCreateUser() throws Exception {
        User user = User.builder().name("Alice").email("alice@example.com").build();
        User savedUser = User.builder().id(1L).name("Alice").email("alice@example.com").build();

        when(userService.createUser(any(User.class))).thenReturn(savedUser);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice"));

        verify(userService, times(1)).createUser(any(User.class));
    }

    @Test
    @WithMockUser(username = "username", roles={"ADMIN"})
    void testGetUserById() throws Exception {
        User user = User.builder().id(1L).name("Alice").email("alice@example.com").build();

        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"));

        verify(userService, times(1)).getUserById(1L);
    }

    @Test
    @WithMockUser(username = "username", roles={"ADMIN"})
    void testGetAllUsersWithPagination() throws Exception {
        // Prepare mock users
        List<UserDTO> userDTOs = Arrays.asList(
                UserDTO.builder().id(1L).name("Alice").email("alice@example.com").build(),
                UserDTO.builder().id(2L).name("Bob").email("bob@example.com").build()
        );

        // Wrap in Page object for pagination
        Page<UserDTO> page = new PageImpl<>(userDTOs);

        // Mock service call
        when(userService.getUsers(eq(""), eq(0), eq(10))).thenReturn(
                page.map(userDTO -> User.builder()
                        .id(userDTO.getId())
                        .name(userDTO.getName())
                        .email(userDTO.getEmail())
                        .build())
        );

        // Perform request
        mockMvc.perform(get("/api/users")
                        .param("page", "0")
                        .param("size", "10")
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Alice"))
                .andExpect(jsonPath("$.content[1].name").value("Bob"));

        // Verify service call
        verify(userService, times(1)).getUsers(eq(""), eq(0), eq(10));
    }


    @Test
    @WithMockUser(username = "username", roles={"ADMIN"})
    void testUpdateUser() throws Exception {
        User updatedUser = User.builder().id(1L).name("Alice Updated").email("alice.new@example.com").build();

        when(userService.updateUser(eq(1L), any(User.class))).thenReturn(updatedUser);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Updated"))
                .andExpect(jsonPath("$.email").value("alice.new@example.com"));

        verify(userService, times(1)).updateUser(eq(1L), any(User.class));
    }

    @Test
    @WithMockUser(username = "username", roles={"ADMIN"})
    void testDeleteUser() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }
}
