package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.model.Instructor;
import ar.edu.unnoba.pm2026.courses.util.JwtTokenUtil;
import ar.edu.unnoba.pm2026.courses.util.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service //pertenece a la capa de logica
public class AuthenticationServiceImp implements AuthenticationService {

    private final InstructorService instructorService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    public AuthenticationServiceImp(InstructorService instructorService, PasswordEncoder passwordEncoder,
            JwtTokenUtil jwtTokenUtil) {

        this.instructorService = instructorService;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;

    }

    @Override
    public String authenticate(Instructor instructor) throws Exception {

        Instructor foundInstructor = instructorService.findByEmail(instructor.getEmail());

        if (foundInstructor == null) {
            throw new Exception("Credenciales inválidas");
        }

        if (!passwordEncoder.verify(instructor.getPassword(), foundInstructor.getPassword())) {
            throw new Exception("Credenciales inválidas");
        }
        //devuelve token JWT con email y rol
        return jwtTokenUtil.generateToken(foundInstructor.getEmail(),"Instructor");
    }

}

