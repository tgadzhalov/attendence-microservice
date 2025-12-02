package com.attendence.attendence_microservice.exceptions;

public class AttendanceNotFoundException extends RuntimeException {
    
    public AttendanceNotFoundException() {
        super();
    }
    
    public AttendanceNotFoundException(String message) {
        super(message);
    }
    
    public AttendanceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

