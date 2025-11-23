package com.attendence.attendence_microservice.service;

import com.attendence.attendence_microservice.model.Attendance;
import com.attendence.attendence_microservice.repository.AttendanceRepository;
import com.attendence.attendence_microservice.util.DtoMapper;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final DtoMapper dtoMapper;

    public AttendanceService(AttendanceRepository attendanceRepository, DtoMapper dtoMapper) {
        this.attendanceRepository = attendanceRepository;
        this.dtoMapper = dtoMapper;
    }
    
    public AttendanceResponseDto save(AttendanceRequestDto requestDto, UUID principalId) {
        if (requestDto == null || principalId == null) {
            throw new IllegalArgumentException("Request and principal ID are required");
        }
        Attendance attendance = dtoMapper.mapToAttendance(requestDto, principalId);
        Attendance savedAttendance = attendanceRepository.save(attendance);
        return dtoMapper.mapToResponseDto(savedAttendance);
    }
    
    public List<AttendanceResponseDto> getStudentAttendances(UUID studentId) {
        if (studentId == null) {
            throw new IllegalArgumentException("Student ID is required");
        }
        List<Attendance> attendances = attendanceRepository.findByStudentId(studentId);
        return dtoMapper.mapToResponseDtoList(attendances);
    }

    public void deleteAttendance(UUID attendanceId) {
        if (attendanceId == null) {
            throw new IllegalArgumentException("Attendance ID is required");
        }
        attendanceRepository.deleteById(attendanceId);
    }
}
