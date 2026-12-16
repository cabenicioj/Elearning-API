package ar.edu.unnoba.pm2026.courses.dto;

public record InstructorEarningsReportDTO(Long courseId, String courseTitle, int enrolledCount, double totalRevenue,
                                          double instructorEarnings) {

}
