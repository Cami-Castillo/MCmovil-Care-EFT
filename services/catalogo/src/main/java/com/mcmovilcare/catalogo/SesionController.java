package com.mcmovilcare.catalogo;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/sesion")
public class SesionController {

    public record Identidad(String usuario, String rol) {}

    public record Entrada(String usuario, String clave) {}

    public record Acceso(
            String token,
            String usuario,
            String rol) {}

    private record Sesion(String usuario, Instant vence) {}

    private final SecureRandom azar = new SecureRandom();

    private final Map<String, Sesion> activas =
            new ConcurrentHashMap<>();

    private final UsuariosService usuarios;

    public SesionController(UsuariosService usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping
    public ResponseEntity<Acceso> entrar(
            @RequestBody Entrada datos) {

        var cuenta = usuarios.autenticar(
                datos.usuario(),
                datos.clave()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED));

        var ahora = Instant.now();

        activas.values().removeIf(
                s -> !ahora.isBefore(s.vence()));

        byte[] bytes = new byte[32];
        azar.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        activas.put(token, new Sesion(
                cuenta.getUsuario(),
                ahora.plusSeconds(28_800)));

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new Acceso(
                        token,
                        cuenta.getUsuario(),
                        cuenta.getRol().name()));
    }

    @GetMapping
    public Identidad consultar(
            @RequestHeader(HttpHeaders.AUTHORIZATION)
            String cabecera) {

        var identidad = validar(cabecera);

        if (identidad == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        return identidad;
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void salir(
            @RequestHeader(HttpHeaders.AUTHORIZATION)
            String cabecera) {

        if (cabecera.startsWith("Bearer ")) {
            activas.remove(cabecera.substring(7));
        }
    }

    Identidad validar(String cabecera) {

        if (cabecera == null ||
                !cabecera.startsWith("Bearer ")) {
            return null;
        }

        String token = cabecera.substring(7);
        var sesion = activas.get(token);

        if (sesion == null) {
            return null;
        }

        if (!Instant.now().isBefore(sesion.vence())) {
            activas.remove(token);
            return null;
        }

        return usuarios.buscar(sesion.usuario())
                .filter(UsuarioEntidad::isActivo)
                .map(u -> new Identidad(
                        u.getUsuario(),
                        u.getRol().name()))
                .orElse(null);
    }

    public void cerrarSesiones(String usuario) {

        activas.entrySet().removeIf(
                e -> e.getValue().usuario().equals(usuario));
    }
}