package com.attendence.attendence_microservice.APITest.AttendanceController;

import com.attendence.attendence_microservice.config.TestSecurityConfig;
import com.attendence.attendence_microservice.model.Attendance;
import com.attendence.attendence_microservice.model.AttendanceStatus;
import com.attendence.attendence_microservice.repository.AttendanceRepository;
import com.attendence.attendence_microservice.service.AttendanceService;
import com.attendence.attendence_microservice.web.dtos.AttendanceRequestDto;
import com.attendence.attendence_microservice.web.dtos.AttendanceResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.securityContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(TestSecurityConfig.class)
public class AttendanceControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    private UUID teacherId;
    private UUID studentId;

    @BeforeEach
    void setUp() {
        teacherId = UUID.randomUUID();
        studentId = UUID.randomUUID();
    }

    @Test
    void postAttendance_whenValidData_thenShouldReturnOk() throws Exception {
        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId)
                .name("Petar Petrov")
                .courseName("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .build();

        org.springframework.security.authentication.UsernamePasswordAuthenticationToken authToken =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        teacherId, null, java.util.Collections.emptyList());

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authToken);

        mockMvc.perform(post("/api/v1/attendance")
                        .with(securityContext(securityContext))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(studentId.toString()))
                .andExpect(jsonPath("$.studentName").value("Petar Petrov"))
                .andExpect(jsonPath("$.studentCourse").value("Test Kurs"))
                .andExpect(jsonPath("$.status").value("ABSENT"))
                .andExpect(jsonPath("$.markedById").value(teacherId.toString()));
    }

    @Test
    void postAttendance_whenStatusIsLate_thenShouldReturnOk() throws Exception {
        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId)
                .name("Georgi Georgiev")
                .courseName("Drug Kurs")
                .status(AttendanceStatus.LATE)
                .build();

        org.springframework.security.authentication.UsernamePasswordAuthenticationToken authToken =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        teacherId, null, java.util.Collections.emptyList());

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authToken);

        mockMvc.perform(post("/api/v1/attendance")
                        .with(securityContext(securityContext))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LATE"))
                .andExpect(jsonPath("$.studentName").value("Georgi Georgiev"));
    }

    @Test
    void getStudentAttendances_whenStudentHasAttendances_thenShouldReturnList() throws Exception {
        Attendance attendance1 = Attendance.builder()
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(teacherId)
                .build();
        attendance1 = attendanceRepository.save(attendance1);

        Attendance attendance2 = Attendance.builder()
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.LATE)
                .markedById(teacherId)
                .build();
        attendance2 = attendanceRepository.save(attendance2);
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/api/v1/attendance/student/{studentId}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].studentId").value(studentId.toString()))
                .andExpect(jsonPath("$[1].studentId").value(studentId.toString()));
    }

    @Test
    void getStudentAttendances_whenStudentHasNoAttendances_thenShouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/student/{studentId}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deleteAttendance_whenValidId_thenShouldReturnNoContent() throws Exception {
        Attendance attendance = Attendance.builder()
                .studentId(studentId)
                .studentName("Petar Petrov")
                .studentCourse("Test Kurs")
                .status(AttendanceStatus.ABSENT)
                .markedById(teacherId)
                .build();
        attendance = attendanceRepository.save(attendance);
        UUID attendanceId = attendance.getId();
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(delete("/api/v1/attendance/{attendanceId}", attendanceId))
                .andExpect(status().isNoContent());

        entityManager.flush();
        entityManager.clear();
        assertFalse(attendanceRepository.findById(attendanceId).isPresent());
    }

    @Test
    void postAttendance_whenInvalidJson_thenShouldReturnBadRequest() throws Exception {
        String invalidJson = "{ invalid json }";

        org.springframework.security.authentication.UsernamePasswordAuthenticationToken authToken =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        teacherId, null, java.util.Collections.emptyList());

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authToken);

        mockMvc.perform(post("/api/v1/attendance")
                        .with(securityContext(securityContext))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postAttendance_whenMissingFields_thenShouldHandleGracefully() throws Exception {
        AttendanceRequestDto requestDto = AttendanceRequestDto.builder()
                .studentId(studentId)
                .name("Petar Petrov")
                .status(AttendanceStatus.ABSENT)
                .build();

        org.springframework.security.authentication.UsernamePasswordAuthenticationToken authToken =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        teacherId, null, java.util.Collections.emptyList());

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authToken);

        mockMvc.perform(post("/api/v1/attendance")
                        .with(securityContext(securityContext))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk());
    }
}

