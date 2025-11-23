package com.attendence.attendence_microservice.web;

import com.attendence.attendence_microservice.service.AttendanceService;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping
    public ResponseEntity<AttendanceResponseDto> postAttendance(
            @RequestBody AttendanceRequestDto requestDto,
            Authentication authentication) {
        UUID principalId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(attendanceService.save(requestDto, principalId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AttendanceResponseDto>> getStudentAttendances(
            @PathVariable UUID studentId) {
        return ResponseEntity.ok(attendanceService.getStudentAttendances(studentId));
    }

    @DeleteMapping("/{attendanceId}")
    public ResponseEntity<Void> deleteAttendance(
            @PathVariable UUID attendanceId) {
        attendanceService.deleteAttendance(attendanceId);
        return ResponseEntity.noContent().build();
    }
}
