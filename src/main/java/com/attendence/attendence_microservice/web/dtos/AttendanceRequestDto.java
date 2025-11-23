package com.attendence.attendence_microservice.web.dtos;

import com.attendence.attendence_microservice.model.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRequestDto {
    private UUID studentId;
    private String name;
    private String courseName;
    private AttendanceStatus status;
}
