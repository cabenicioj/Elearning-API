package ar.edu.unnoba.pm2026.courses;

import ar.edu.unnoba.pm2026.courses.model.Administrator;
import ar.edu.unnoba.pm2026.courses.repository.AdministratorRepository;
import ar.edu.unnoba.pm2026.courses.util.PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TpApplication {

	public static void main(String[] args) {
		SpringApplication.run(TpApplication.class, args);
	}

	@Bean //permitira inyectarla en la capa service
	public PasswordEncoder passwordEncoder(){
		return new PasswordEncoder();
	}

	@Bean //permitira inyectarla en la capa service
	//ejecucion automatica + creacion de admin inicial
	public CommandLineRunner initAdmin(PasswordEncoder passwordEncoder, AdministratorRepository administratorRepository){
		return (args) -> {
			if (administratorRepository.count() == 0){
				Administrator administrator = new Administrator();
				administrator.setEmail("admin@unnoba.edu.ar");
				administrator.setPassword(passwordEncoder.encode("admin"));
				administrator.setName("admin");
				administrator.setSurname("admin");
				administratorRepository.save(administrator);
			}
		};

	}
}
