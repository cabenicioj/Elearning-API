package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Speciality;

import java.util.List;

public record UpdateInstructorProfileDTO(String name, String surName, List<Speciality> specialityList) {

}
