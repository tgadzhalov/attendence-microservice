package com.attendence.attendence_microservice.service;

import com.attendence.attendence_microservice.exceptions.AttendanceNotFoundException;
import com.attendence.attendence_microservice.model.Attendance;
import com.attendence.attendence_microservice.repository.AttendanceRepository;
import com.attendence.attendence_microservice.util.DtoMapper;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final DtoMapper dtoMapper;

    public AttendanceService(AttendanceRepository attendanceRepository, DtoMapper dtoMapper) {
        this.attendanceRepository = attendanceRepository;
        this.dtoMapper = dtoMapper;
    }
    
    public AttendanceResponseDto save(AttendanceRequestDto requestDto, UUID principalId) {
        if (principalId == null) {
            throw new IllegalArgumentException("Principal ID is required");
        }
        log.info("Creating attendance record for studentId: {}, markedBy: {}, status: {}", 
            requestDto.getStudentId(), principalId, requestDto.getStatus());
        Attendance attendance = dtoMapper.mapToAttendance(requestDto, principalId);
        Attendance savedAttendance = attendanceRepository.save(attendance);
        log.info("Attendance record created successfully with id: {}", savedAttendance.getId());
        return dtoMapper.mapToResponseDto(savedAttendance);
    }
    
    public List<AttendanceResponseDto> getStudentAttendances(UUID studentId) {
        if (studentId == null) {
            throw new IllegalArgumentException("Student ID is required");
        }
        log.debug("Retrieving attendance records for studentId: {}", studentId);
        List<Attendance> attendances = attendanceRepository.findByStudentId(studentId);
        log.debug("Found {} attendance records for studentId: {}", attendances.size(), studentId);
        return dtoMapper.mapToResponseDtoList(attendances);
    }

    public void deleteAttendance(UUID attendanceId) {
        if (attendanceId == null) {
            throw new IllegalArgumentException("Attendance ID is required");
        }
        log.info("Deleting attendance record with id: {}", attendanceId);
        
        if (!attendanceRepository.existsById(attendanceId)) {
            throw new AttendanceNotFoundException("Attendance record not found with id: " + attendanceId);
        }
        
        attendanceRepository.deleteById(attendanceId);
        log.info("Attendance record deleted successfully with id: {}", attendanceId);
    }
}
