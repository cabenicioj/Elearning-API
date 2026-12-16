package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Speciality;

import java.util.List;

public record   AdminInstructorSummaryDTO(Long id, String name, String lastName, String email,
                                        List<Speciality> specialities, int totalCourses, long publishedCourses) {

}
