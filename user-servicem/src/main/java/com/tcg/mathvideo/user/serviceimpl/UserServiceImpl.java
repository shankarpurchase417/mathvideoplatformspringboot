package com.tcg.mathvideo.user.serviceimpl;

import com.tcg.mathvideo.user.dto.CourseDto;
import com.tcg.mathvideo.user.dto.UserDto;
import com.tcg.mathvideo.user.dto.UserRegistrationDto;
import com.tcg.mathvideo.user.entity.User;
import com.tcg.mathvideo.user.repository.UserRepository;
import com.tcg.mathvideo.user.security.JwtUtils;
import com.tcg.mathvideo.user.service.UserService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service // 1. Isse bataya ki yeh ek service class hai
public class UserServiceImpl implements UserService {

    @Autowired // 2. UserRepository ko inject kiya
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public UserDto registerUser(UserRegistrationDto userRegistrationDto) {
        User user = new User();
        BeanUtils.copyProperties(userRegistrationDto, user);

        // password ko hash karein
        user.setPassword(passwordEncoder.encode(userRegistrationDto.getPassword()));
        user.setRole("STUDENT");

        User savedUser = userRepository.save(user);

        UserDto userDto = new UserDto();
        BeanUtils.copyProperties(savedUser, userDto);
        return userDto;
    }

    @Override
    public UserDto findByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            return null; // Agar user nahi mila to null return karein
        }
        UserDto userDto = new UserDto();
        BeanUtils.copyProperties(user, userDto);
        return userDto;
    }

    @Override
    public String authenticateUser(String email, String password) {
        User user = userRepository.findByEmail(email);
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return jwtUtils.generateToken(user.getEmail(), user.getRole());
        }
        return null;
    }
    
    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
            .map(user -> {
                UserDto userDto = new UserDto();
                BeanUtils.copyProperties(user, userDto);
                return userDto;
            })
            .collect(Collectors.toList());
    }
    
    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    
    @Override
    public Long countUsers() {
        return userRepository.count();
    }
    
    @Override
    public Set<Long> getPurchasedCourses(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        return user.getPurchasedCourses();
    }
    
    @Override
    public void addCourseToUser(Long userId, Long courseId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        user.getPurchasedCourses().add(courseId);
        userRepository.save(user);
    }
}
