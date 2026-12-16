package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.model.Instructor;

public interface AuthenticationService {

    String authenticate(Instructor instructor) throws Exception;

}
