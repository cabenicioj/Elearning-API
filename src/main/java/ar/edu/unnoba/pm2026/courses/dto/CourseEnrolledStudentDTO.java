package ar.edu.unnoba.pm2026.courses.dto;


import java.time.LocalDate;

public record CourseEnrolledStudentDTO(Long studentId, String name, String lastName, String dni, String email,
                                       LocalDate enrollmentDate, double finalPrice) {

}
