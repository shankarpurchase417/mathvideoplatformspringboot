package com.mathvideoplatform.frontend.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ModelAttribute;
import com.mathvideoplatform.frontend.dto.CourseDto;
import com.mathvideoplatform.frontend.dto.OrderRequestDto;
import com.mathvideoplatform.frontend.dto.TransactionResponseDto;
import com.mathvideoplatform.frontend.dto.UserLoginDto;
import com.mathvideoplatform.frontend.dto.UserRegistrationDto;
import com.mathvideoplatform.frontend.dto.VideoDto;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Controller
public class FrontendController {

    @Value("${course.service.url}")
    private String courseServiceUrl;
    
    @Value("${user.service.url}")
    private String userServiceUrl;

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping("/")
    public String showHomePage(Model model) {
        model.addAttribute("title", "Home");
        return "index";
    }
    
    @GetMapping("/courses")
    public String showCoursesPage(Model model) {
        String apiUrl = courseServiceUrl + "/courses";
        ResponseEntity<List<CourseDto>> response = restTemplate.exchange(
            apiUrl,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<CourseDto>>() {}
        );
        List<CourseDto> courses = response.getBody();

        model.addAttribute("title", "Courses");
        model.addAttribute("courses", courses);
        return "courses";
    }
    
    @GetMapping("/courses/{id}")
    public String showCourseDetailPage(@PathVariable Long id, Model model) {
        // Course Microservice se course ka data laana
        String courseApiUrl = courseServiceUrl + "/courses/" + id;
        ResponseEntity<CourseDto> courseResponse = restTemplate.exchange(
            courseApiUrl,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<CourseDto>() {}
        );
        CourseDto course = courseResponse.getBody();

        // Course ke demo videos laana
        String videosApiUrl = courseServiceUrl + "/videos/demo/" + id;
        ResponseEntity<List<VideoDto>> videosResponse = restTemplate.exchange(
            videosApiUrl,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<VideoDto>>() {}
        );
        List<VideoDto> demoVideos = videosResponse.getBody();
        
        model.addAttribute("title", course.getName());
        model.addAttribute("course", course);
        model.addAttribute("demoVideos", demoVideos);
        
        return "course_detail";
    }
    
    @GetMapping("/watch/{videoId}")
    public String showVideoPlayerPage(@PathVariable Long videoId, Model model) {
        String videoApiUrl = courseServiceUrl + "/videos/" + videoId;
        ResponseEntity<VideoDto> videoResponse = restTemplate.exchange(
            videoApiUrl,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<VideoDto>() {}
        );
        VideoDto video = videoResponse.getBody();
        
        model.addAttribute("title", video.getTitle());
        model.addAttribute("video", video);
        
        return "video_player";
    }
    
    @GetMapping("/watch/paid/{videoId}/{courseId}/{userId}")
    public String showFullVideoPlayerPage(@PathVariable Long videoId, @PathVariable Long courseId, @PathVariable Long userId, Model model) {
        // Check if user has paid for the course
        String accessApiUrl = courseServiceUrl + "/courses/" + courseId + "/check-access?userId=" + userId;
        ResponseEntity<Boolean> accessResponse = restTemplate.exchange(
            accessApiUrl,
            HttpMethod.GET,
            null,
            Boolean.class
        );
        
        if (Boolean.TRUE.equals(accessResponse.getBody())) {
            // Agar user ne payment kar di hai, to sabhi videos dikhayen
            String videoApiUrl = courseServiceUrl + "/videos/paid/" + courseId; // Note: Yahan hum paid videos ka API call karenge
            // ... (baki logic)
        } else {
            // Agar payment nahi ki hai, to error page dikhayen
            return "redirect:/courses/" + courseId + "?error=access-denied";
        }
        
        return "video_player";
    }

    
    @PostMapping("/createOrder/{courseId}")
    @ResponseBody
    public TransactionResponseDto createOrder(@PathVariable Long courseId) {
        Long userId = 1L; // Abhi ke liye hardcoded user id

        OrderRequestDto orderRequestDto = new OrderRequestDto();
        // course details ko API se laakar amount set karen
        orderRequestDto.setAmount(100);
        orderRequestDto.setCourseId(courseId);
        orderRequestDto.setUserId(userId);

        String paymentApiUrl = "http://localhost:8086/api/payment/create_order";
        ResponseEntity<TransactionResponseDto> response = restTemplate.postForEntity(
            paymentApiUrl, orderRequestDto, TransactionResponseDto.class
        );

        return response.getBody();
    }
    
    @GetMapping("/my-courses")
    public String showMyCoursesPage(Model model) {
        // Abhi ke liye hardcoded user id
        Long userId = 1L;
        
        String userApiUrl = "http://localhost:8082/api/users/" + userId + "/courses";
        ResponseEntity<Set<Long>> courseIdsResponse = restTemplate.exchange(
            userApiUrl,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<Set<Long>>() {}
        );
        Set<Long> purchasedCourseIds = courseIdsResponse.getBody();
        
        // Course Microservice ko call karke course details laayen
        List<CourseDto> myCourses = new ArrayList<>();
        for (Long courseId : purchasedCourseIds) {
            String courseApiUrl = "http://localhost:8082/courses/" + courseId;
            ResponseEntity<CourseDto> courseResponse = restTemplate.exchange(
                courseApiUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<CourseDto>() {}
            );
            myCourses.add(courseResponse.getBody());
        }

        model.addAttribute("title", "My Courses");
        model.addAttribute("myCourses", myCourses);
        return "my_courses";
    }
    
    
    

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("title", "Register");
        return "register";
    }
    
    @PostMapping("/register")
    public String registerUser(@ModelAttribute UserRegistrationDto userRegistrationDto, RedirectAttributes redirectAttributes) {
        String userApiUrl = "http://localhost:8081/users/register";
        try {
            restTemplate.postForEntity(userApiUrl, userRegistrationDto, Void.class);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Registration failed. Please try again.");
            return "redirect:/register";
        }
    }
    
    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("title", "Login");
        return "login";
    }
    
    @PostMapping("/login")
    public String loginUser(@ModelAttribute UserLoginDto userLoginDto, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        String userApiUrl = userServiceUrl + "/users/login";
        try {
            ResponseEntity<String> apiResponse = restTemplate.postForEntity(userApiUrl, userLoginDto, String.class);
            
            if (apiResponse.getStatusCode().is2xxSuccessful() && apiResponse.hasBody()) {
                String jwtToken = apiResponse.getBody();
                
                Cookie cookie = new Cookie("jwtToken", jwtToken);
                cookie.setHttpOnly(true);
                cookie.setSecure(false);
                cookie.setMaxAge(24 * 60 * 60);
                cookie.setPath("/");
                response.addCookie(cookie);
                
                return "redirect:/my-courses";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Login failed. Please try again.");
            return "redirect:/login";
        }
        
        redirectAttributes.addFlashAttribute("errorMessage", "Login failed. Please try again.");
        return "redirect:/login";
    }
    
    @GetMapping("/student")
    public String showStudentLandingPage(Model model) {
        model.addAttribute("title", "Welcome to Platform");
        return "student_landing"; // naya student landing page
    }
    
}
