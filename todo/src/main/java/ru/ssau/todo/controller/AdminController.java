package ru.ssau.todo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.service.CustomUserDetailsService;

@RestController
@RequestMapping("/admin/users")
public class AdminController {
    @Autowired
    private CustomUserDetailsService userDetailsService;

    public AdminController(CustomUserDetailsService userService) {
        this.userDetailsService = userService;
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<Void> updateRole(@PathVariable long id, @RequestParam String role) {
        userDetailsService.updateUserRole(id, role);
        return ResponseEntity.ok().build();
    }
}
