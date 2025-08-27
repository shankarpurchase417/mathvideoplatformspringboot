package com.mathvideoplatform.admin.controller;

import com.mathvideoplatform.admin.dto.CourseDto;
import com.mathvideoplatform.admin.dto.UserDto;
import com.mathvideoplatform.admin.dto.VideoDto;
import com.mathvideoplatform.admin.service.AdminVideoService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminFrontendController {

    @Value("${user.service.url}")
    private String userServiceUrl;

    @Value("${course.service.url}")
    private String courseServiceUrl;

    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private AdminVideoService adminvideoservice;

    @GetMapping("/dashboard")
    public String showAdminDashboard(Model model, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }

        if (jwtToken == null) {
            return "redirect:/auth/login";
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Long> coursesCountResponse = restTemplate.exchange(
                    courseServiceUrl + "/courses/count",
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Long>() {}
            );

            ResponseEntity<Long> usersCountResponse = restTemplate.exchange(
                    userServiceUrl + "/users/count",
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Long>() {}
            );

            model.addAttribute("title", "Admin Dashboard");
            model.addAttribute("totalCourses", coursesCountResponse.getBody());
            model.addAttribute("totalUsers", usersCountResponse.getBody());
            model.addAttribute("paidUsers", 0);

            return "admin_dashboard";

        } catch (HttpClientErrorException.Forbidden e) {
            return "redirect:/auth/login";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/auth/login";
        }
    }

    @GetMapping("/courses")
    public String manageCourses(Model model, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String apiUrl = courseServiceUrl + "/courses";
        ResponseEntity<List<CourseDto>> response = restTemplate.exchange(
            apiUrl, HttpMethod.GET, entity, new ParameterizedTypeReference<List<CourseDto>>() {}
        );
        List<CourseDto> courses = response.getBody();
        model.addAttribute("title", "Manage Courses");
        model.addAttribute("courses", courses);
        return "admin_courses";
    }

    @GetMapping("/courses/new")
    public String showCourseForm(Model model, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("title", "Add New Course");
        model.addAttribute("courseDto", new CourseDto());
        return "admin_course_form";
    }

    @GetMapping("/courses/edit/{id}")
    public String showEditCourseForm(@PathVariable Long id, Model model, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String apiUrl = courseServiceUrl + "/courses/" + id;
        ResponseEntity<CourseDto> response = restTemplate.exchange(
            apiUrl, HttpMethod.GET, entity, new ParameterizedTypeReference<CourseDto>() {}
        );
        CourseDto courseDto = response.getBody();
        model.addAttribute("title", "Edit Course");
        model.addAttribute("courseDto", courseDto);
        return "admin_course_form";
    }

    @PostMapping("/courses/save")
    public String saveCourse(@ModelAttribute CourseDto courseDto, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<CourseDto> entity = new HttpEntity<>(courseDto, headers);
        
        String apiUrl = courseServiceUrl + "/courses";
        try {
            if (courseDto.getId() == null) {
                restTemplate.postForEntity(apiUrl, entity, CourseDto.class);
                redirectAttributes.addFlashAttribute("successMessage", "Course added successfully!");
            } else {
                restTemplate.put(apiUrl + "/" + courseDto.getId(), entity);
                redirectAttributes.addFlashAttribute("successMessage", "Course updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving course.");
        }
        return "redirect:/admin/courses";
    }
    
    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String apiUrl = courseServiceUrl + "/courses/" + id;
        try {
            restTemplate.exchange(apiUrl, HttpMethod.DELETE, entity, Void.class);
            redirectAttributes.addFlashAttribute("successMessage", "Course deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting course.");
        }
        return "redirect:/admin/courses";
    }

    @GetMapping("/videos")
    public String manageVideos(Model model, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String apiUrl = courseServiceUrl + "/videos";
        ResponseEntity<List<VideoDto>> response = restTemplate.exchange(
            apiUrl, HttpMethod.GET, entity, new ParameterizedTypeReference<List<VideoDto>>() {}
        );
        List<VideoDto> videos = response.getBody();
        model.addAttribute("title", "Manage Videos");
        model.addAttribute("videos", videos);
        return "admin_videos";
    }

    @GetMapping("/videos/new")
    public String showVideoForm(Model model) {
        List<CourseDto> courses;
        try {
            String apiUrl = courseServiceUrl + "/courses";
            ResponseEntity<List<CourseDto>> response = restTemplate.exchange(
                apiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<List<CourseDto>>() {}
            );
            courses = response.getBody();
        } catch (Exception e) {
            courses = new ArrayList<>();
            System.out.println("Failed to fetch courses: " + e.getMessage());
        }

        model.addAttribute("title", "Upload New Video");
        model.addAttribute("videoDto", new VideoDto());
        model.addAttribute("courses", courses);
        return "admin_video_form";
    }



    @GetMapping("/videos/edit/{id}")
    public String showEditVideoForm(@PathVariable Long id, Model model, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String videoApiUrl = courseServiceUrl + "/videos/" + id;
        ResponseEntity<VideoDto> videoResponse = restTemplate.exchange(
            videoApiUrl, HttpMethod.GET, entity, new ParameterizedTypeReference<VideoDto>() {}
        );
        ResponseEntity<List<CourseDto>> coursesResponse = restTemplate.exchange(
            courseServiceUrl + "/courses", HttpMethod.GET, entity, new ParameterizedTypeReference<List<CourseDto>>() {}
        );
        model.addAttribute("title", "Edit Video");
        model.addAttribute("videoDto", videoResponse.getBody());
        model.addAttribute("courses", coursesResponse.getBody());
        return "admin_video_form";
    }
    
 // com.mathvideoplatform.admin.controller.AdminFrontendController.java

    @PostMapping("/videos/save")
    public String saveVideo(@ModelAttribute VideoDto videoDto,
                            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
                            @RequestParam(value = "thumbnailFile", required = false) MultipartFile thumbnailFile,
                            HttpServletRequest request,
                            RedirectAttributes ra) {
        try {
            String token = extractJwtFromCookie(request); // raw token

            if (videoDto.getId() == null) {
                // Create new video
                adminvideoservice.createVideo(videoDto, videoFile, thumbnailFile, token);
                ra.addFlashAttribute("successMessage", "Video uploaded successfully!");
            } else {
                // Update existing video
                adminvideoservice.updateVideo(videoDto, videoFile, thumbnailFile, token);
                ra.addFlashAttribute("successMessage", "Video updated successfully!");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            ra.addFlashAttribute("errorMessage", "Error saving video: " + ex.getMessage());
        }
        return "redirect:/admin/videos";
    }

    private String extractJwtFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        return Arrays.stream(request.getCookies())
                .filter(c -> "jwtToken".equals(c.getName()))
                .findFirst()
                .map(Cookie::getValue)
                .orElse(null);
    }



    @PostMapping("/videos/{id}/delete")
    public String deleteVideo(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String apiUrl = courseServiceUrl + "/videos/" + id;
        try {
            restTemplate.exchange(apiUrl, HttpMethod.DELETE, entity, Void.class);
            redirectAttributes.addFlashAttribute("successMessage", "Video deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting video.");
        }
        return "redirect:/admin/videos";
    }
    
    @GetMapping("/users")
    public String manageUsers(Model model, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String apiUrl = userServiceUrl + "/users";
        ResponseEntity<List<UserDto>> response = restTemplate.exchange(
            apiUrl, HttpMethod.GET, entity, new ParameterizedTypeReference<List<UserDto>>() {}
        );
        List<UserDto> users = response.getBody();
        model.addAttribute("title", "Manage Users");
        model.addAttribute("users", users);
        return "admin_users";
    }
    
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        String jwtToken = null;
        if (request.getCookies() != null) {
            Optional<Cookie> jwtCookie = Arrays.stream(request.getCookies())
                    .filter(cookie -> "jwtToken".equals(cookie.getName()))
                    .findFirst();
            if (jwtCookie.isPresent()) {
                jwtToken = jwtCookie.get().getValue();
            }
        }
        
        if (jwtToken == null) {
            return "redirect:/auth/login";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String apiUrl = userServiceUrl + "/users/" + id;
        try {
            restTemplate.exchange(apiUrl, HttpMethod.DELETE, entity, Void.class);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting user.");
        }
        return "redirect:/admin/users";
    }

    private File convertMultipartToFile(MultipartFile file) throws IOException {
        File convFile = new File(System.getProperty("java.io.tmpdir") + "/" + file.getOriginalFilename());
        convFile.createNewFile();
        FileOutputStream fos = new FileOutputStream(convFile);
        fos.write(file.getBytes());
        fos.close();
        return convFile;
    }
}