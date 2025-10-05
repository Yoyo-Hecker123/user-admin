package com.example.user_admin.controller;

import com.example.user_admin.dto.RegisterRequest;
import com.example.user_admin.dto.UserDto;
import com.example.user_admin.model.Role;
import com.example.user_admin.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping
    public List<UserDto> listAll(Authentication auth) {
        if (!auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new RuntimeException("Access denied");
        }
        return userService.listAll();
    }

    @PostMapping
    public UserDto createUser(@RequestBody RegisterRequest req, Authentication auth) {
        if (!auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new RuntimeException("Access denied");
        }
        return userService.createAsAdmin(req, Set.of(Role.ROLE_USER));
    }

    @PutMapping("/{id}")
    public UserDto updateUser(@PathVariable Long id, @RequestBody RegisterRequest req, Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        String username = auth.getName();
        if (!isAdmin && !userService.findById(id).getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }
        return userService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id, Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        String username = auth.getName();
        if (!isAdmin && !userService.findById(id).getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }
        userService.deleteById(id);
    }
}
