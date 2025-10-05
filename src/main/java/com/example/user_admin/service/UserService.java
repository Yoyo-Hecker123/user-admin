package com.example.user_admin.service;

import com.example.user_admin.dto.RegisterRequest;
import com.example.user_admin.dto.UserDto;
import com.example.user_admin.model.Role;
import com.example.user_admin.model.UserEntity;
import com.example.user_admin.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Normal user registration → default role USER
    public UserDto registerUser(String username, String password) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRoles(Set.of(Role.ROLE_USER)); // default role
        UserEntity saved = userRepository.save(user);
        return toDto(saved);
    }

    // Admin registration → specific roles
    public UserDto createAsAdmin(RegisterRequest request, Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            roles = Set.of(Role.ROLE_USER); // fallback
        }
        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(roles);
        UserEntity saved = userRepository.save(user);
        return toDto(saved);
    }

    // List all users
    public List<UserDto> listAll() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    // Find user by ID
    public UserDto findById(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toDto(user);
    }

    // Update user
    public UserDto update(Long id, RegisterRequest req) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        // Ensure user has at least one role
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.setRoles(Set.of(Role.ROLE_USER));
        }
        UserEntity updated = userRepository.save(user);
        return toDto(updated);
    }

    // Delete
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    // Find by username
    public Optional<UserEntity> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Entity → DTO
    private UserDto toDto(UserEntity user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        // Ensure roles are never null
        dto.setRoles(user.getRoles() != null && !user.getRoles().isEmpty() ? user.getRoles() : Set.of(Role.ROLE_USER));
        return dto;
    }
}
