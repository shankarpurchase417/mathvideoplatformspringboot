package com.tcg.mathvideo.user.controller;

import com.tcg.mathvideo.user.dto.CourseDto;
import com.tcg.mathvideo.user.dto.UserDto;
import com.tcg.mathvideo.user.dto.UserRegistrationDto;
import com.tcg.mathvideo.user.service.UserService;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // 1. isse bataya ki yeh ek restful controller hai
@RequestMapping("/users") // 2. saare endpoints ka base path
public class UserController {

    @Autowired // 3. dependency injection
    private UserService userService;

    // user register karne ke liye endpoint
    @PostMapping("/register") // 4. http post request ke liye
    public ResponseEntity<UserDto> registerUser(@RequestBody UserRegistrationDto userRegistrationDto) {
        UserDto registeredUser = userService.registerUser(userRegistrationDto);
        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
    }
    
 // Login functionality ke liye endpoint
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody UserRegistrationDto userDto) {
        String token = userService.authenticateUser(userDto.getEmail(), userDto.getPassword());
        if (token != null) {
            return new ResponseEntity<>(token, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Invalid email or password.", HttpStatus.UNAUTHORIZED);
        }
    }
    
    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    
    @GetMapping("/count")
    public ResponseEntity<Long> countUsers() {
        return new ResponseEntity<>(userService.countUsers(), HttpStatus.OK);
    }
    
    @GetMapping("/{userId}/courses")
    public ResponseEntity<Set<Long>> getPurchasedCourses(@PathVariable Long userId) {
        Set<Long> courseIds = userService.getPurchasedCourses(userId);
        return new ResponseEntity<>(courseIds, HttpStatus.OK);
    }
    
    @PutMapping("/{userId}/add-course")
    public ResponseEntity<Void> addCourseToUser(@PathVariable Long userId, @RequestParam Long courseId) {
        userService.addCourseToUser(userId, courseId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
