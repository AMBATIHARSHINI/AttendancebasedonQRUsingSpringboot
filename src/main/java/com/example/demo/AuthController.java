package com.example.demo;

import com.google.zxing.WriterException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private QrService qrService;

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String name,
                               @RequestParam String email,
                               @RequestParam String password,
                               Model model) throws WriterException, IOException {

        // Save user
        User user = new User(name, email, password);
        User saved = userService.registerUser(user);

        // Generate QR code
        String qrData = saved.getId() + ":" + saved.getEmail();
        String fileName = qrService.generateUniqueFileName("qr_" + saved.getId());
        String qrPath = qrService.generateQRCode(qrData, fileName);
        saved.setQrCodePath(qrPath);
        userService.registerUser(saved);

        model.addAttribute("name", saved.getName());
        model.addAttribute("qrPath", qrPath);
        return "register-success";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        Model model) {
        return userService.login(email, password)
                .map(u -> {
                    model.addAttribute("user", u);
                    return "uploadQR"; // page after login
                })
                .orElseGet(() -> {
                    model.addAttribute("error", "Invalid credentials!");
                    return "login";
                });
    }
}
