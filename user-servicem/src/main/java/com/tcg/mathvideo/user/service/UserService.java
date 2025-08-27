package com.tcg.mathvideo.user.service;

import java.util.List;
import java.util.Set;

import com.tcg.mathvideo.user.dto.CourseDto;
import com.tcg.mathvideo.user.dto.UserDto;
import com.tcg.mathvideo.user.dto.UserRegistrationDto;

public interface UserService {
    // Ye method user ko register karne ke liye hoga
    UserDto registerUser(UserRegistrationDto userRegistrationDto);
    
    // Ye method user ke email se use dhoondne ke liye hoga
    UserDto findByEmail(String email);

    // Ye method login authentication ke liye hoga
    String authenticateUser(String email, String password);
    
    List<UserDto> getAllUsers();
    
    void deleteUser(Long id);
    
    Long countUsers();
    
    Set<Long> getPurchasedCourses(Long userId);
    
    void addCourseToUser(Long userId, Long courseId);
}
