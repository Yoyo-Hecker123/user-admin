package com.example.user_admin.dto;

import com.example.user_admin.model.Role;
import java.util.Set;

public class UserDto {

    private Long id;
    private String username;
    private Set<Role> roles;  // add this

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Set<Role> getRoles() { return roles; }   // getter
    public void setRoles(Set<Role> roles) { this.roles = roles; }  // setter
}
