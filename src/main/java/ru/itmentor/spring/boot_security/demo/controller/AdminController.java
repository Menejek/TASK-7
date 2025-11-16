package ru.itmentor.spring.boot_security.demo.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.itmentor.spring.boot_security.demo.model.Role;
import ru.itmentor.spring.boot_security.demo.model.User;
import ru.itmentor.spring.boot_security.demo.service.RoleService;
import ru.itmentor.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminController (UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/")
    public List<User> allUsers () {
        return userService.getAll();
    }

    public static class UserDTO {
        public String username;
        public String password;
        public String firstName;
        public String lastname;
        public Set<String> roles = new HashSet<>();
    }

    @PutMapping("/user")
    public ResponseEntity<?> createrUser (@RequestBody UserDTO dto) {
        if (userService.getByUsername(dto.username) != null) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        User user = new User();
        user.setUsername(dto.username);
        user.setPassword(dto.password);
        user.setFirstName(dto.firstName);
        user.setLastName(dto.lastname);
        Set<Role> roles = dto.roles.stream()
                .map(rn -> {
                    Role role = roleService.getByName(rn);
                    if (role == null) role = roleService.save(new Role (rn));
                    return role;
                })
                .collect(Collectors.toSet());
        user.setRoles(roles);
        userService.save(user);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/user/{id}")
    public ResponseEntity<?> deleteUser (@PathVariable("id") Long id) {
        if (userService.getById(id) == null) return ResponseEntity.notFound().build();
        userService.delete(id);
        return ResponseEntity.ok().build();
    }
}
