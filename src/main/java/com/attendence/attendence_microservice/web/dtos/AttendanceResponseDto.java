package com.attendence.attendence_microservice.web.dtos;

import com.attendence.attendence_microservice.model.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponseDto {
    private UUID id;
    private UUID studentId;
    private AttendanceStatus status;
    private UUID markedById;
    private String studentName;
    private String studentCourse;
    private LocalDateTime createdAt;
}
