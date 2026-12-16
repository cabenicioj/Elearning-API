package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Speciality;
import ar.edu.unnoba.pm2026.courses.model.StateCourse;

import java.time.LocalDate;


public record AdminCourseSummaryDTO(Long id, String title, String description, LocalDate startDate, LocalDate endDate,
                                    int maxCapacity, long enrolledCount, double basePrice, Speciality speciality,
                                    StateCourse state, String instructorName) {

}
