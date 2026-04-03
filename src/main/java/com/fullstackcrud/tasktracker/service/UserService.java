package com.fullstackcrud.tasktracker.service;

import com.fullstackcrud.tasktracker.dto.AuthResponse;
import com.fullstackcrud.tasktracker.dto.RegisterRequest;
import com.fullstackcrud.tasktracker.dto.UserDto;
import com.fullstackcrud.tasktracker.dto.UserUpsertRequest;
import java.util.List;

public interface UserService {

    List<UserDto> getAllUsers();

    UserDto getUserById(Long id);

    UserDto createUser(UserUpsertRequest request);

    UserDto updateUser(Long id, UserUpsertRequest request);

    void deleteUser(Long id);

    AuthResponse register(RegisterRequest request);

    AuthResponse getCurrentUser(String email);
}
