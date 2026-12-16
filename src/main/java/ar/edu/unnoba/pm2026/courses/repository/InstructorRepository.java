package ar.edu.unnoba.pm2026.courses.repository;

import ar.edu.unnoba.pm2026.courses.model.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository //integrara la capa de datos para luego integrarlo a la capa service
public interface InstructorRepository extends JpaRepository<Instructor, Long> {
    //hereda metodos crud (save, find, delete, etc...)

    //busca un instructor donde el atributo en param coincida con el parametro
    Instructor findByEmail(@Param("email") String email);

}
