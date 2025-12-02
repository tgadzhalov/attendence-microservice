package com.attendence.attendence_microservice.UnitTest.AttendanceService;

import com.attendence.attendence_microservice.model.Attendance;
import com.attendence.attendence_microservice.model.AttendanceStatus;
import com.attendence.attendence_microservice.repository.AttendanceRepository;
import com.attendence.attendence_microservice.service.AttendanceService;
import com.attendence.attendence_microservice.util.DtoMapper;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SaveAttendanceTest {

    @InjectMocks
    private AttendanceService attendanceService;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private DtoMapper dtoMapper;

    @Test
    void save_whenValidData_thenShouldSaveAttendance() {
        UUID principalId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId)
                .name("Petar Petrov")
                .courseName("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .build();

        Attendance attendance = Attendance.builder()
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(principalId)
                .build();

        Attendance savedAttendance = Attendance.builder()
                .id(UUID.randomUUID())
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(principalId)
                .build();

        AttendanceResponseDto responseDto = AttendanceResponseDto.builder()
                .id(savedAttendance.getId())
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(principalId)
                .build();

        when(dtoMapper.mapToAttendance(requestDto, principalId)).thenReturn(attendance);
        when(attendanceRepository.save(attendance)).thenReturn(savedAttendance);
        when(dtoMapper.mapToResponseDto(savedAttendance)).thenReturn(responseDto);

        AttendanceResponseDto result = attendanceService.save(requestDto, principalId);

        assertNotNull(result);
        assertEquals(savedAttendance.getId(), result.getId());
        assertEquals(studentId, result.getStudentId());
        assertEquals("Petar Petrov", result.getStudentName());
        assertEquals("Test Kurs", result.getStudentCourse());
        assertEquals(AttendanceStatus.ABSENT, result.getStatus());
        assertEquals(principalId, result.getMarkedById());

        verify(dtoMapper, times(1)).mapToAttendance(requestDto, principalId);
        verify(attendanceRepository, times(1)).save(attendance);
        verify(dtoMapper, times(1)).mapToResponseDto(savedAttendance);
    }

    @Test
    void save_whenRequestDtoIsNull_thenShouldThrowException() {
        UUID principalId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.save(null, principalId);
        });

        verify(dtoMapper, never()).mapToAttendance(any(), any());
        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void save_whenPrincipalIdIsNull_thenShouldThrowException() {
        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(UUID.randomUUID())
                .name("Petar Petrov")
                .courseName("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .build();

        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.save(requestDto, null);
        });

        verify(dtoMapper, never()).mapToAttendance(any(), any());
        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void save_whenStatusIsLate_thenShouldSaveCorrectly() {
        UUID principalId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId)
                .name("Georgi Georgiev")
                .courseName("Drug Kurs")
                .status(AttendanceStatus.LATE)
                .build();

        Attendance attendance = Attendance.builder()
                .studentId(studentId)
                .studentName("Georgi Georgiev")
                .studentCourse("Drug Kurs")
                .status(AttendanceStatus.LATE)
                .markedById(principalId)
                .build();

        Attendance savedAttendance = Attendance.builder()
                .id(UUID.randomUUID())
                .studentId(studentId)
                .studentName("Georgi Georgiev")
                .studentCourse("Drug Kurs")
                .status(AttendanceStatus.LATE)
                .markedById(principalId)
                .build();

        AttendanceResponseDto responseDto = AttendanceResponseDto.builder()
                .id(savedAttendance.getId())
                .studentId(studentId)
                .studentName("Georgi Georgiev")
                .studentCourse("Drug Kurs")
                .status(AttendanceStatus.LATE)
                .markedById(principalId)
                .build();

        when(dtoMapper.mapToAttendance(requestDto, principalId)).thenReturn(attendance);
        when(attendanceRepository.save(attendance)).thenReturn(savedAttendance);
        when(dtoMapper.mapToResponseDto(savedAttendance)).thenReturn(responseDto);

        AttendanceResponseDto result = attendanceService.save(requestDto, principalId);

        assertNotNull(result);
        assertEquals(AttendanceStatus.LATE, result.getStatus());
        verify(attendanceRepository, times(1)).save(attendance);
    }
}
