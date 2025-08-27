package com.mathvideoplatform.admin.controller;

import com.mathvideoplatform.admin.dto.UserLoginDto;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AdminLoginController {

    @Value("${user.service.url}")
    private String userServiceUrl;

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("userLoginDto", new UserLoginDto());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute UserLoginDto userLoginDto,
                        HttpServletResponse response,
                        RedirectAttributes redirectAttributes) {
        String loginUrl = userServiceUrl + "/users/login";
        try {
            ResponseEntity<String> apiResponse = restTemplate.postForEntity(loginUrl, userLoginDto, String.class);
            
            if (apiResponse.getStatusCode().is2xxSuccessful() && apiResponse.hasBody()) {
                String jwtToken = apiResponse.getBody();
                
                Cookie cookie = new Cookie("jwtToken", jwtToken);
                cookie.setHttpOnly(true);
                cookie.setSecure(false);
                cookie.setMaxAge(24 * 60 * 60);
                cookie.setPath("/");
                //cookie.setDomain("localhost"); 
                response.addCookie(cookie);
                
                // अब सफल होने पर /admin/dashboard पर रीडायरेक्ट करें
                return "redirect:http://localhost:8083/admin/dashboard";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password.");
            return "redirect:/auth/login";
        }
        
        redirectAttributes.addFlashAttribute("error", "Invalid email or password.");
        return "redirect:/auth/login";
    }
    
    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwtToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
        
        return "redirect:/auth/login";
    }
}

