package ar.edu.unnoba.pm2026.courses.repository;

import ar.edu.unnoba.pm2026.courses.model.Administrator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository //integrara la capa de datos para luego integrarlo a la capa service
public interface AdministratorRepository extends JpaRepository<Administrator, Long> {
    //hereda metodos crud (save, find, delete, etc...)

    //busca un administrator donde el atributo de param coincida con el parametro
    Administrator findByEmail(@Param("email") String email);

}
