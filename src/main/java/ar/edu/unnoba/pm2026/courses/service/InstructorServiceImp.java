package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.UpdateInstructorProfileDTO;
import ar.edu.unnoba.pm2026.courses.model.Instructor;
import ar.edu.unnoba.pm2026.courses.repository.InstructorRepository;
import ar.edu.unnoba.pm2026.courses.util.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service //pertenece a la capa de logica
public class InstructorServiceImp implements InstructorService {

    private final InstructorRepository instructorRepository;
    private final PasswordEncoder passwordEncoder;

    public InstructorServiceImp(InstructorRepository instructorRepository, PasswordEncoder passwordEncoder) {
        this.instructorRepository = instructorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    //creacion de instructor
    public void create(Instructor instructor) throws Exception {
        //validacion basica para evitar NullPointerException
        if (instructor == null || instructor.getEmail() == null || instructor.getEmail().isBlank()
                || instructor.getPassword() == null || instructor.getPassword().isBlank()) {
            throw new IllegalArgumentException("Email y contraseña obligatorios");
        }
        //busca en la BD instructor con email existente
        if (instructorRepository.findByEmail(instructor.getEmail()) != null) {
            throw new Exception("Ya existe un instructor registrado con este email");
        }
        //exige q la lista de especialidades no este vacia
        if (instructor.getSpecialities() == null || instructor.getSpecialities().isEmpty()) {
            throw new Exception("Debe indicar al menos una especialidad");
        }
        //encripta contraseña
        String contraseniaHash = passwordEncoder.encode(instructor.getPassword());
        instructor.setPassword(contraseniaHash);
        //guarda nuevo instructor
        instructorRepository.save(instructor);
    }

    @Override
    public Instructor findByEmail(String email) {
        return instructorRepository.findByEmail(email);
    }

    @Override
    //actualiza perfil pero solo con los datos q llegan con el DTO
    public Instructor updateProfile(Long instructorId, UpdateInstructorProfileDTO dto) throws Exception {
        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new Exception("Instructor no encontrado"));

        //actualiza el campo q no este vacio
        if (dto.name() != null && !dto.name().isBlank()) {
            instructor.setName(dto.name());
        }
        if (dto.surName() != null && !dto.surName().isBlank()) {
            instructor.setSurname(dto.surName());
        }
        if (dto.specialityList() != null) {
            if (dto.specialityList().isEmpty()) {
                throw new Exception("La lista de especialidades no puede estar vacía");
            }
            instructor.setSpecialities(dto.specialityList());
        }

        return instructorRepository.save(instructor);

    }

}

