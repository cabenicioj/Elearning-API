package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.model.Instructor;

public interface AuthorizationService {

    Instructor authorize(String token) throws Exception;

}
