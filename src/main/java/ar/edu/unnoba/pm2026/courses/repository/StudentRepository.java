package ar.edu.unnoba.pm2026.courses.repository;

import ar.edu.unnoba.pm2026.courses.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository //integrara la capa de datos para luego integrarlo a la capa service
public interface StudentRepository extends JpaRepository<Student, Long> {
    //hereda metodos crud (save, find, delete, etc...)


    Student findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByDni(String dni);
}
