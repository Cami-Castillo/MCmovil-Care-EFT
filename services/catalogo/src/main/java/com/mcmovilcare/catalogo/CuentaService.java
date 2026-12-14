package com.mcmovilcare.catalogo;

import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CuentaService {

    public record Perfil(
            String usuario,
            String nombre,
            String correo,
            String rol) {}

    public record Registro(
            Perfil perfil,
            String codigoRecuperacion) {}

    private final UsuariosRepo repository;
    private final ClaveSegura claves;
    private final CodigoRecuperacion codigos;

    public CuentaService(
            UsuariosRepo repository,
            ClaveSegura claves,
            CodigoRecuperacion codigos) {

        this.repository = repository;
        this.claves = claves;
        this.codigos = codigos;
    }

    @Transactional
    public Registro registrar(
            String usuario,
            String nombre,
            String correo,
            String clave) {

        usuario = normalizar(usuario);
        correo = normalizar(correo);

        validarDatos(nombre, correo);
        validarClave(clave);

        if (!usuario.matches("[a-z0-9._-]{4,80}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Usuario invalido");
        }

        if (repository.existsById(usuario) ||
                repository.existsByCorreoIgnoreCase(correo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Usuario o correo registrado");
        }

        String codigo = codigos.generar();

        var cuenta = new UsuarioEntidad(
                usuario,
                nombre.trim(),
                correo,
                claves.codificar(clave),
                Rol.CLIENTE);

        cuenta.setRecuperacionHash(
                claves.codificar(codigo));

        repository.saveAndFlush(cuenta);

        return new Registro(perfil(cuenta), codigo);
    }

    public Perfil consultar(String usuario) {
        return perfil(obtener(usuario));
    }

    @Transactional
    public Perfil actualizar(
            String usuario,
            String nombre,
            String correo) {

        correo = normalizar(correo);
        validarDatos(nombre, correo);

        var cuenta = obtener(usuario);

        var existente = repository
                .findByCorreoIgnoreCase(correo);

        if (existente.isPresent() &&
                !existente.get().getUsuario().equals(usuario)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Correo registrado");
        }

        cuenta.setNombre(nombre.trim());
        cuenta.setCorreo(correo);

        repository.saveAndFlush(cuenta);

        return perfil(cuenta);
    }

    @Transactional
    public String generarRecuperacion(
            String usuario,
            String claveActual) {

        var cuenta = obtener(usuario);

        if (claveActual == null ||
                claveActual.length() > 128 ||
                !claves.verificar(
                        claveActual, cuenta.getClaveHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        String codigo = codigos.generar();

        cuenta.setRecuperacionHash(
                claves.codificar(codigo));

        repository.saveAndFlush(cuenta);

        return codigo;
    }

    @Transactional
    public void recuperar(
            String usuario,
            String codigo,
            String nuevaClave) {

        validarClave(nuevaClave);

        if (codigo == null ||
                !codigo.matches("[A-Za-z0-9_-]{32}")) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        var cuenta = repository
                .buscarParaRecuperacion(normalizar(usuario))
                .filter(UsuarioEntidad::isActivo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED));

        if (!claves.verificar(
                codigo, cuenta.getRecuperacionHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        cuenta.setClaveHash(
                claves.codificar(nuevaClave));

        cuenta.setRecuperacionHash(null);

        repository.saveAndFlush(cuenta);
    }

    private UsuarioEntidad obtener(String usuario) {

        return repository.findById(usuario)
                .filter(UsuarioEntidad::isActivo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED));
    }

    private Perfil perfil(UsuarioEntidad cuenta) {

        return new Perfil(
                cuenta.getUsuario(),
                cuenta.getNombre(),
                cuenta.getCorreo(),
                cuenta.getRol().name());
    }

    private String normalizar(String valor) {

        return valor == null
                ? ""
                : valor.trim().toLowerCase(Locale.ROOT);
    }

    private void validarDatos(
            String nombre, String correo) {

        if (nombre == null ||
                nombre.trim().length() < 2 ||
                nombre.trim().length() > 120 ||
                correo.length() > 150 ||
                !correo.matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nombre o correo invalido");
        }
    }

    private void validarClave(String clave) {

        if (clave == null ||
                clave.length() < 8 ||
                clave.length() > 128) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Clave debe tener entre 8 y 128 caracteres");
        }
    }
}