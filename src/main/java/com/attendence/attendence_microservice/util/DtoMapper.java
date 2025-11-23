package com.attendence.attendence_microservice.util;

import com.attendence.attendence_microservice.model.Attendance;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class DtoMapper {
    public Attendance mapToAttendance(AttendanceRequestDto attendanceRequestDto, UUID principalId){
        return Attendance.builder()
                .studentId(attendanceRequestDto.getStudentId())
                .status(attendanceRequestDto.getStatus())
                .studentCourse(attendanceRequestDto.getCourseName())
                .studentName(attendanceRequestDto.getName())
                .markedById(principalId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public AttendanceResponseDto mapToResponseDto(Attendance attendance) {
        return AttendanceResponseDto.builder()
                .id(attendance.getId())
                .studentId(attendance.getStudentId())
                .createdAt(attendance.getCreatedAt())
                .studentCourse(attendance.getStudentCourse())
                .studentName(attendance.getStudentName())
                .status(attendance.getStatus())
                .markedById(attendance.getMarkedById())
                .build();
    }
    
    public List<AttendanceResponseDto> mapToResponseDtoList(List<Attendance> attendances) {
        return attendances.stream()
                .map(this::mapToResponseDto)
                .toList();
    }
}
