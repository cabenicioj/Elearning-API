package ar.edu.unnoba.pm2026.courses.dto;

public record AdminStudentSummaryDTO(Long id, String name, String lastName,String dni, String email,
                                     int enrolledCoursesCount) {

}
