package com.attendence.attendence_microservice.web;

import com.attendence.attendence_microservice.service.AttendanceService;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping
    public ResponseEntity<AttendanceResponseDto> postAttendance(
            @Valid @RequestBody AttendanceRequestDto requestDto,
            Authentication authentication) {
        UUID principalId = (UUID) authentication.getPrincipal();
        log.info("POST /api/v1/attendance - Creating attendance for studentId: {}", requestDto.getStudentId());
        return ResponseEntity.ok(attendanceService.save(requestDto, principalId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AttendanceResponseDto>> getStudentAttendances(
            @PathVariable UUID studentId) {
        log.debug("GET /api/v1/attendance/student/{} - Retrieving attendances", studentId);
        return ResponseEntity.ok(attendanceService.getStudentAttendances(studentId));
    }

    @DeleteMapping("/{attendanceId}")
    public ResponseEntity<Void> deleteAttendance(
            @PathVariable UUID attendanceId) {
        log.info("DELETE /api/v1/attendance/{} - Deleting attendance", attendanceId);
        attendanceService.deleteAttendance(attendanceId);
        return ResponseEntity.noContent().build();
    }
}
