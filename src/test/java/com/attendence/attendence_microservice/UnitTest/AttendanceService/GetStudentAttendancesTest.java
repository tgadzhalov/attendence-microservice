package com.attendence.attendence_microservice.UnitTest.AttendanceService;

import com.attendence.attendence_microservice.model.Attendance;
import com.attendence.attendence_microservice.model.AttendanceStatus;
import com.attendence.attendence_microservice.repository.AttendanceRepository;
import com.attendence.attendence_microservice.service.AttendanceService;
import com.attendence.attendence_microservice.util.DtoMapper;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GetStudentAttendancesTest {

    @InjectMocks
    private AttendanceService attendanceService;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private DtoMapper dtoMapper;

    @Test
    void getStudentAttendances_whenStudentHasAttendances_thenShouldReturnList() {
        UUID studentId = UUID.randomUUID();
        UUID attendanceId1 = UUID.randomUUID();
        UUID attendanceId2 = UUID.randomUUID();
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
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .build();

        List<Attendance> attendances = List.of(attendance1, attendance2);

        AttendanceResponseDto responseDto1 = AttendanceResponseDto.builder()
                .id(attendanceId1)
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(markedById)
                .createdAt(attendance1.getCreatedAt())
                .build();

        AttendanceResponseDto responseDto2 = AttendanceResponseDto.builder()
                .id(attendanceId2)
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.LATE)
                .markedById(markedById)
                .createdAt(attendance2.getCreatedAt())
                .build();

        List<AttendanceResponseDto> responseDtos = List.of(responseDto1, responseDto2);

        when(attendanceRepository.findByStudentId(studentId)).thenReturn(attendances);
        when(dtoMapper.mapToResponseDtoList(attendances)).thenReturn(responseDtos);

        List<AttendanceResponseDto> result = attendanceService.getStudentAttendances(studentId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(attendanceId1, result.get(0).getId());
        assertEquals(attendanceId2, result.get(1).getId());
        assertEquals(AttendanceStatus.ABSENT, result.get(0).getStatus());
        assertEquals(AttendanceStatus.LATE, result.get(1).getStatus());

        verify(attendanceRepository, times(1)).findByStudentId(studentId);
        verify(dtoMapper, times(1)).mapToResponseDtoList(attendances);
    }

    @Test
    void getStudentAttendances_whenStudentHasNoAttendances_thenShouldReturnEmptyList() {
        UUID studentId = UUID.randomUUID();

        when(attendanceRepository.findByStudentId(studentId)).thenReturn(Collections.emptyList());
        when(dtoMapper.mapToResponseDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        List<AttendanceResponseDto> result = attendanceService.getStudentAttendances(studentId);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(attendanceRepository, times(1)).findByStudentId(studentId);
        verify(dtoMapper, times(1)).mapToResponseDtoList(Collections.emptyList());
    }

    @Test
    void getStudentAttendances_whenStudentIdIsNull_thenShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.getStudentAttendances(null);
        });

        verify(attendanceRepository, never()).findByStudentId(any());
        verify(dtoMapper, never()).mapToResponseDtoList(any());
    }
}
