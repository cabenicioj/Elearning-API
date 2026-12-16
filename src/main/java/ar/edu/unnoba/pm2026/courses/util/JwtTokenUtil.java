package ar.edu.unnoba.pm2026.courses.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Date;

@Component //se crea una instancia (bean) para poder inyectarla en cualq lado
public class JwtTokenUtil {

    private static final String TOKEN = "Bearer "; //prefijo para token
    private static final long TIMEEXP = 10L * 24 * 60 * 60 * 1000; //10 dias

    @Value("${jwt.secret}") //inyecta valor externo
    private String secret;

    //genera token recibiendo el subject(email)
    public String generateToken(String subject) {
        String token = JWT.create()
                .withSubject(subject) //agg email al payload del token
                .withExpiresAt(new Date(System.currentTimeMillis() + TIMEEXP)) //define fecha expiracion
                .sign(Algorithm.HMAC512(secret)); //firma token con HMAC 512 + clave secreta
        return TOKEN + token;
    }

    //genera token recibiendo el subject(email) + rol
    public String generateToken(String subject, String role) {
        String token = JWT.create() //agg email al payload del token
                .withSubject(subject)
                .withClaim("role", role) //agg rol en el payload
                .withExpiresAt(new Date(System.currentTimeMillis() + TIMEEXP))
                .sign(Algorithm.HMAC512(secret));
        return TOKEN + token;
    }

    //obtiene rol dentro del payload del token
    public String getRole(String token){
        String cleanToken = clearToken(token);
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC512(secret)).build().verify(cleanToken); //valida y decodifica
        return decodedJWT.getClaim("role").asString();
    }

    public String clearToken(String token){
        if (token != null && token.startsWith(TOKEN)) {
            return token.substring(TOKEN.length());
        } // necesitamos limpiar el token ya que sino va a tirar error de todas formas porque
          // la libreria jwt no sabe acerca del http, solo necesita recibir el jwt puro, el "Bearer" no forma parte del token.
            // si no limpiamos el token va a saltar a la excepcion siempre
        return token;
    }

    //verifica token
    public boolean verify(String token) {
        //token vacio?
        if(token==null || token.isBlank()){
            return false;
        }
        try {
            String cleanToken= clearToken(token); //quita prefijo
            JWT.require(Algorithm.HMAC512(secret)).build().verify(cleanToken); //valida firma
            return true;
        } catch (JWTVerificationException e) {
            return false;
        }
    }

    //valida token + rol esperado
    public boolean verifyRole(String token, String expectedRole) {
        if(!verify(token)){
            return false;
        }
        String role = getRole(token);
        return expectedRole != null && expectedRole.equals(role);
    }

    //devuelve el subject(email) dentro del payload del token
    public String getSubject(String token){
        String cleanToken = clearToken(token); //quita prefijo
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC512(secret)).build().verify(cleanToken); //decodifica token
        return decodedJWT.getSubject();
    }

}



