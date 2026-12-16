package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Speciality;

import java.time.LocalDate;

public record StudentCourseResponseDTO(Long id, String title, String description, LocalDate firstDate, LocalDate lastDate,
                                       Speciality speciality, double basePrice, int quota, int availableQuota, String instructor,
                                       double applicablePrice, boolean alreadyEnrolled) {

}
