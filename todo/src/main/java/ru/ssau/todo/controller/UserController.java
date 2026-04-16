package ru.ssau.todo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.dto.UserDto;
import ru.ssau.todo.service.CustomUserDetailsService;


@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserDto userDto){
        try {
            userDetailsService.register(userDto);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/me")
    public ResponseEntity<UserDto> updateMe(@RequestBody UserDto dto){
        return ResponseEntity.ok(userDetailsService.updateMe(dto));
    }

}
