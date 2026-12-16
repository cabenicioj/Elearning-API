package ar.edu.unnoba.pm2026.courses.util;

import com.password4j.Password;
import org.springframework.stereotype.Component;

@Component //se crea una instancia (bean) para poder inyectarla en cualq lado
public class PasswordEncoder {

    //recibe un password en txt plano y devuelve un hash de Bcrypt
    public String encode(String rawPassword){
        return Password.hash(rawPassword).withBcrypt().getResult();
    }

    //recibe password en txt plano y un password hash. verifica q sean validos entre si
    public boolean verify(String rawPassword,String encodedPassword) {
        return Password.check(rawPassword, encodedPassword).withBcrypt();
    }

}
