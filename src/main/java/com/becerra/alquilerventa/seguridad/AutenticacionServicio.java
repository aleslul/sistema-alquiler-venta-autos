package com.becerra.alquilerventa.seguridad;

import com.becerra.alquilerventa.dao.impl.PersonaDAOImpl;
import com.becerra.alquilerventa.dao.impl.TokenSesionDAO;
import com.becerra.alquilerventa.modelo.Persona;
import com.becerra.alquilerventa.modelo.TokenSesion;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.mindrot.jbcrypt.BCrypt;

public class AutenticacionServicio {
    private final PersonaDAOImpl personaDAO = new PersonaDAOImpl();
    private final TokenSesionDAO tokenDAO = new TokenSesionDAO();

    public JwtUtil.TokenGenerado iniciarSesion(String correo, String contrasena, String ip, String agente) {
        if (vacio(correo) || vacio(contrasena)) {
            throw new AutenticacionException("Ingrese correo y contraseña.");
        }

        Persona p = personaDAO.buscarParaLogin(correo.trim());
        if (p == null || !contrasenaCorrecta(contrasena, p.getPasswordHash())) {
            throw new AutenticacionException("Correo o contraseña incorrectos.");
        }

        if (!"Activo".equalsIgnoreCase(p.getEstadoUsuario())) {
            throw new AutenticacionException("El usuario está deshabilitado.");
        }

        JwtUtil.TokenGenerado tg = JwtUtil.generar(p);
        
        TokenSesion ts = new TokenSesion();
        ts.setPersona(p);
        ts.setJti(tg.jti());
        ts.setFechaEmision(LocalDateTime.ofInstant(tg.emision(), ZoneId.systemDefault()));
        ts.setFechaExpiracion(LocalDateTime.ofInstant(tg.expiracion(), ZoneId.systemDefault()));
        ts.setIp(ip);
        ts.setAgenteUsuario(agente);

        tokenDAO.registrar(ts);
        personaDAO.registrarAcceso(p.getPersonaId());

        return tg;
    }

    public void cerrarSesion(String token, boolean todas) {
        if (vacio(token)) return;
        UsuarioSesion us;
        try {
            us = JwtUtil.validar(token);
        } catch (ExpiredJwtException e) {
            Claims c = e.getClaims();
            us = new UsuarioSesion(c.get("uid", Integer.class), c.getSubject(), c.get("nombre", String.class), c.get("rol", String.class), c.getId(), c.getExpiration());
        } catch (JwtException | IllegalArgumentException e) {
            return;
        }

        if (todas && us.getId() != null) {
            tokenDAO.revocarTodas(us.getId());
        } else {
            tokenDAO.revocar(us.getJti());
        }
    }

    private boolean contrasenaCorrecta(String plana, String hash) {
        try {
            return hash != null && BCrypt.checkpw(plana, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    public static class AutenticacionException extends RuntimeException {
        public AutenticacionException(String mensaje) { super(mensaje); }
    }
}