package com.attendence.attendence_microservice.UnitTest.DtoMapper;

import com.attendence.attendence_microservice.model.Attendance;
import com.attendence.attendence_microservice.model.AttendanceStatus;
import com.attendence.attendence_microservice.util.DtoMapper;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class DtoMapperTest {

    private final DtoMapper dtoMapper = new DtoMapper();

    @Test
    void mapToAttendance_whenValidData_thenShouldMapCorrectly() {
        UUID principalId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId)
                .name("Petar Petrov")
                .courseName("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .build();

        Attendance result = dtoMapper.mapToAttendance(requestDto, principalId);

        assertNotNull(result);
        assertEquals(studentId, result.getStudentId());
        assertEquals("Petar Petrov", result.getStudentName());
        assertEquals("Test Kurs", result.getStudentCourse());
        assertEquals(AttendanceStatus.ABSENT, result.getStatus());
        assertEquals(principalId, result.getMarkedById());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
    }

    @Test
    void mapToAttendance_whenStatusIsLate_thenShouldMapCorrectly() {
        UUID principalId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId)
                .name("Georgi Georgiev")
                .courseName("Drug Kurs")
                .status(AttendanceStatus.LATE)
                .build();

        Attendance result = dtoMapper.mapToAttendance(requestDto, principalId);

        assertNotNull(result);
        assertEquals(AttendanceStatus.LATE, result.getStatus());
        assertEquals("Georgi Georgiev", result.getStudentName());
    }

    @Test
    void mapToResponseDto_whenValidAttendance_thenShouldMapCorrectly() {
        UUID attendanceId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID markedById = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.now();

        Attendance attendance = Attendance.builder()
                .id(attendanceId)
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(markedById)
                .createdAt(createdAt)
                .updatedAt(LocalDateTime.now())
                .build();

        AttendanceResponseDto result = dtoMapper.mapToResponseDto(attendance);

        assertNotNull(result);
        assertEquals(attendanceId, result.getId());
        assertEquals(studentId, result.getStudentId());
        assertEquals("Petar Petrov", result.getStudentName());
        assertEquals("Test Kurs", result.getStudentCourse());
        assertEquals(AttendanceStatus.ABSENT, result.getStatus());
        assertEquals(markedById, result.getMarkedById());
        assertEquals(createdAt, result.getCreatedAt());
    }

    @Test
    void mapToResponseDtoList_whenValidList_thenShouldMapAll() {
        UUID attendanceId1 = UUID.randomUUID();
        UUID attendanceId2 = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID markedById = UUID.randomUUID();

        Attendance attendance1 = Attendance.builder()
                .id(attendanceId1)
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(markedById)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Attendance attendance2 = Attendance.builder()
                .id(attendanceId2)
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.LATE)
                .markedById(markedById)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        List<Attendance> attendances = Arrays.asList(attendance1, attendance2);

        List<AttendanceResponseDto> result = dtoMapper.mapToResponseDtoList(attendances);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(attendanceId1, result.get(0).getId());
        assertEquals(attendanceId2, result.get(1).getId());
        assertEquals(AttendanceStatus.ABSENT, result.get(0).getStatus());
        assertEquals(AttendanceStatus.LATE, result.get(1).getStatus());
    }

    @Test
    void mapToResponseDtoList_whenEmptyList_thenShouldReturnEmptyList() {
        List<Attendance> attendances = List.of();

        List<AttendanceResponseDto> result = dtoMapper.mapToResponseDtoList(attendances);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}



