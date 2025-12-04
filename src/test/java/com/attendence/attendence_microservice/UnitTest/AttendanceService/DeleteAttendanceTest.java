package com.attendence.attendence_microservice.UnitTest.AttendanceService;

import com.attendence.attendence_microservice.repository.AttendanceRepository;
import com.attendence.attendence_microservice.service.AttendanceService;
import com.attendence.attendence_microservice.util.DtoMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeleteAttendanceTest {

    @InjectMocks
    private AttendanceService attendanceService;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private DtoMapper dtoMapper;

    @Test
    void deleteAttendance_whenValidId_thenShouldDelete() {
        UUID attendanceId = UUID.randomUUID();

        when(attendanceRepository.existsById(attendanceId)).thenReturn(true);
        doNothing().when(attendanceRepository).deleteById(attendanceId);

        assertDoesNotThrow(() -> {
            attendanceService.deleteAttendance(attendanceId);
        });

        verify(attendanceRepository, times(1)).existsById(attendanceId);
        verify(attendanceRepository, times(1)).deleteById(attendanceId);
    }

    @Test
    void deleteAttendance_whenAttendanceIdIsNull_thenShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.deleteAttendance(null);
        });

        verify(attendanceRepository, never()).deleteById(any());
    }
}
