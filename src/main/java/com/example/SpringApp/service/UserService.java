package com.example.SpringApp.service;

import com.example.SpringApp.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;


public interface UserService {

    User createUser(User user);

    User getUserById(Long id);

    List<User> getAllUsers();

    User updateUser(Long id, User user);

    Page<User> getUsers(String nameFilter, int page, int size);

    void deleteUser(Long id);
}
