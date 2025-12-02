package com.attendence.attendence_microservice.IntegrationTest.AttendanceService;

import com.attendence.attendence_microservice.model.Attendance;
import com.attendence.attendence_microservice.model.AttendanceStatus;
import com.attendence.attendence_microservice.repository.AttendanceRepository;
import com.attendence.attendence_microservice.service.AttendanceService;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AttendanceServiceITest {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EntityManager entityManager;

    private UUID teacherId;
    private UUID studentId1;
    private UUID studentId2;

    @BeforeEach
    void setUp() {
        teacherId = UUID.randomUUID();
        studentId1 = UUID.randomUUID();
        studentId2 = UUID.randomUUID();
    }

    @Test
    void save_whenValidData_thenShouldSaveAttendance() {
        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId1)
                .name("Petar Petrov")
                .courseName("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .build();

        AttendanceResponseDto result = attendanceService.save(requestDto, teacherId);
        entityManager.flush();
        entityManager.clear();

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(studentId1, result.getStudentId());
        assertEquals("Petar Petrov", result.getStudentName());
        assertEquals("Test Kurs", result.getStudentCourse());
        assertEquals(AttendanceStatus.ABSENT, result.getStatus());
        assertEquals(teacherId, result.getMarkedById());
        assertNotNull(result.getCreatedAt());

        Attendance savedAttendance = attendanceRepository.findById(result.getId()).orElse(null);
        assertNotNull(savedAttendance);
        assertEquals(studentId1, savedAttendance.getStudentId());
        assertEquals("Petar Petrov", savedAttendance.getStudentName());
    }

    @Test
    void save_whenStatusIsLate_thenShouldSaveCorrectly() {
        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId1)
                .name("Georgi Georgiev")
                .courseName("Drug Kurs")
                .status(AttendanceStatus.LATE)
                .build();

        AttendanceResponseDto result = attendanceService.save(requestDto, teacherId);
        entityManager.flush();
        entityManager.clear();

        assertNotNull(result);
        assertEquals(AttendanceStatus.LATE, result.getStatus());
        assertEquals("Georgi Georgiev", result.getStudentName());
    }

    @Test
    void save_whenRequestDtoIsNull_thenShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.save(null, teacherId);
        });
    }

    @Test
    void save_whenPrincipalIdIsNull_thenShouldThrowException() {
        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId1)
                .name("Petar Petrov")
                .courseName("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .build();

        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.save(requestDto, null);
        });
    }

    @Test
    void getStudentAttendances_whenStudentHasAttendances_thenShouldReturnList() {
        Attendance attendance1 = Attendance.builder()
                .studentId(studentId1)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(teacherId)
                .build();
        final UUID attendance1Id = attendanceRepository.save(attendance1).getId();

        Attendance attendance2 = Attendance.builder()
                .studentId(studentId1)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.LATE)
                .markedById(teacherId)
                .build();
        final UUID attendance2Id = attendanceRepository.save(attendance2).getId();
        entityManager.flush();
        entityManager.clear();

        List<AttendanceResponseDto> result = attendanceService.getStudentAttendances(studentId1);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(a -> a.getId().equals(attendance1Id)));
        assertTrue(result.stream().anyMatch(a -> a.getId().equals(attendance2Id)));
    }

    @Test
    void getStudentAttendances_whenStudentHasNoAttendances_thenShouldReturnEmptyList() {
        List<AttendanceResponseDto> result = attendanceService.getStudentAttendances(studentId1);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getStudentAttendances_whenMultipleStudents_thenShouldReturnOnlyRequestedStudent() {
        Attendance attendance1 = Attendance.builder()
                .studentId(studentId1)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(teacherId)
                .build();
        final UUID attendance1Id = attendanceRepository.save(attendance1).getId();

        Attendance attendance2 = Attendance.builder()
                .studentId(studentId2)
                .studentName("Georgi Georgiev")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.LATE)
                .markedById(teacherId)
                .build();
        attendanceRepository.save(attendance2);
        entityManager.flush();
        entityManager.clear();

        List<AttendanceResponseDto> result = attendanceService.getStudentAttendances(studentId1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(attendance1Id, result.get(0).getId());
        assertEquals(studentId1, result.get(0).getStudentId());
    }

    @Test
    void getStudentAttendances_whenStudentIdIsNull_thenShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.getStudentAttendances(null);
        });
    }

    @Test
    void deleteAttendance_whenValidId_thenShouldDelete() {
        Attendance attendance = Attendance.builder()
                .studentId(studentId1)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(teacherId)
                .build();
        attendance = attendanceRepository.save(attendance);
        UUID attendanceId = attendance.getId();
        entityManager.flush();
        entityManager.clear();

        assertDoesNotThrow(() -> {
            attendanceService.deleteAttendance(attendanceId);
        });
        entityManager.flush();
        entityManager.clear();

        assertFalse(attendanceRepository.findById(attendanceId).isPresent());
    }

    @Test
    void deleteAttendance_whenAttendanceIdIsNull_thenShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.deleteAttendance(null);
        });
    }

    @Test
    void saveAndGet_whenMultipleOperations_thenShouldWorkCorrectly() {
        AttendanceRequestDto requestDto1 = AttendanceRequestDto.builder()
                .studentId(studentId1)
                .name("Petar Petrov")
                .courseName("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .build();

        AttendanceRequestDto requestDto2 = AttendanceRequestDto.builder()
                .studentId(studentId1)
                .name("Petar Petrov")
                .courseName("Test Kurs")
                .status(AttendanceStatus.LATE)
                .build();

        AttendanceResponseDto saved1 = attendanceService.save(requestDto1, teacherId);
        AttendanceResponseDto saved2 = attendanceService.save(requestDto2, teacherId);
        entityManager.flush();
        entityManager.clear();

        List<AttendanceResponseDto> result = attendanceService.getStudentAttendances(studentId1);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(a -> a.getId().equals(saved1.getId())));
        assertTrue(result.stream().anyMatch(a -> a.getId().equals(saved2.getId())));
    }
}
