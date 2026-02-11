package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.google.zxing.NotFoundException;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

@Controller
public class QrController {

    @Autowired
    private QrService qrService;

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/uploadQR")
    public String showUploadForm() {
        return "uploadQR";
    }

    @PostMapping("/uploadQR")
    public String handleUpload(@RequestParam("file") MultipartFile file, Model model) {
        if (file.isEmpty()) {
            model.addAttribute("message", "Please select a QR image to upload");
            return "upload-result";
        }

        try {
            File temp = File.createTempFile("qr_upload_", ".png");
            file.transferTo(temp);
            String decoded = qrService.decodeQRCode(temp);
            if (decoded == null || !decoded.contains(":")) {
                model.addAttribute("message", "Invalid QR content");
                return "upload-result";
            }

            String[] parts = decoded.split(":", 2);
            Long id = Long.parseLong(parts[0]);
            String email = parts[1];

            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty() || !userOpt.get().getEmail().equals(email)) {
                model.addAttribute("message", "QR does not match any user");
                return "upload-result";
            }

            attendanceService.markAttendance(id, email);
            model.addAttribute("message", "Attendance marked successfully for " + email);

        } catch (NotFoundException e) {
            model.addAttribute("message", "QR code not found in image");
        } catch (Exception e) {
            model.addAttribute("message", "Error: " + e.getMessage());
        }
        return "upload-result";
    }
}
