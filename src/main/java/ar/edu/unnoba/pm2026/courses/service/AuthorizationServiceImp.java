package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.model.Instructor;
import ar.edu.unnoba.pm2026.courses.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service //pertenece a la capa de logica
public class AuthorizationServiceImp implements AuthorizationService {

    private final JwtTokenUtil jwtTokenUtil;
    private final InstructorService instructorService;

    @Autowired //opcional cuando hay un solo constructor
    public AuthorizationServiceImp(JwtTokenUtil jwtTokenUtil,  InstructorService instructorService) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.instructorService = instructorService;
    }

    @Override
    public Instructor authorize(String token) throws Exception {
        //valida token
        if (!jwtTokenUtil.verifyRole(token, "Instructor")) {
            throw new Exception("Token inválido o expirado");
        }

        String email = jwtTokenUtil.getSubject(token);
        Instructor instructor = instructorService.findByEmail(email);

        if (instructor == null) {
            throw new Exception("Instructor no encontrado");
        }

        return instructor;
    }
}
