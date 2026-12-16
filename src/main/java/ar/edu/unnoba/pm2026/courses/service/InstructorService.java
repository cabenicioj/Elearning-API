package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.UpdateInstructorProfileDTO;
import ar.edu.unnoba.pm2026.courses.model.Instructor;

public interface InstructorService {

    void create(Instructor instructor) throws Exception;

    Instructor findByEmail(String email);

    Instructor updateProfile(Long instructorId, UpdateInstructorProfileDTO dto) throws Exception;

}
