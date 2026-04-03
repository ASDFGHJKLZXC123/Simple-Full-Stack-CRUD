package com.fullstackcrud.tasktracker.service.impl;

import com.fullstackcrud.tasktracker.dto.AuthResponse;
import com.fullstackcrud.tasktracker.dto.RegisterRequest;
import com.fullstackcrud.tasktracker.dto.UserDto;
import com.fullstackcrud.tasktracker.dto.UserUpsertRequest;
import com.fullstackcrud.tasktracker.entity.User;
import com.fullstackcrud.tasktracker.exception.DuplicateResourceException;
import com.fullstackcrud.tasktracker.exception.ResourceNotFoundException;
import com.fullstackcrud.tasktracker.repository.UserRepository;
import com.fullstackcrud.tasktracker.service.UserService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        return toDto(findUser(id));
    }

    @Override
    public UserDto createUser(UserUpsertRequest request) {
        ensureEmailAvailable(request.getEmail(), null);

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        return toDto(userRepository.save(user));
    }

    @Override
    public UserDto updateUser(Long id, UserUpsertRequest request) {
        User user = findUser(id);
        ensureEmailAvailable(request.getEmail(), id);
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        return toDto(userRepository.save(user));
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.delete(findUser(id));
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with this email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        User saved = userRepository.save(user);
        return new AuthResponse(saved.getId(), saved.getName(), saved.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email " + email));
        return new AuthResponse(user.getId(), user.getName(), user.getEmail());
    }

    private void ensureEmailAvailable(String email, Long currentUserId) {
        userRepository.findByEmail(email)
                .filter(existing -> currentUserId == null || !existing.getId().equals(currentUserId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("A user with this email already exists");
                });
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    private UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }
}
