package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    public Attendance markAttendance(Long userId, String email) {
        Attendance a = new Attendance(userId, email, LocalDateTime.now());
        return attendanceRepository.save(a);
    }

    public List<Attendance> getAttendanceByUserId(Long userId) {
        return attendanceRepository.findByUserId(userId);
    }

    public List<Attendance> getAttendanceByEmail(String email) {
        return attendanceRepository.findByEmail(email);
    }
}
