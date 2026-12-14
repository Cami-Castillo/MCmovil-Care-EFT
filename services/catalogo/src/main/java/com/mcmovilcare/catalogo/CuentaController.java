package com.mcmovilcare.catalogo;

import java.util.Locale;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/usuarios")
public class CuentaController {

    public record EntradaRegistro(
            String usuario,
            String nombre,
            String correo,
            String clave) {}

    public record EntradaPerfil(
            String nombre,
            String correo) {}

    public record EntradaRecuperacion(
            String usuario,
            String codigo,
            String nuevaClave) {}

    public record EntradaCodigo(String claveActual) {}

    private final CuentaService cuentas;
    private final SesionController sesiones;

    public CuentaController(
            CuentaService cuentas,
            SesionController sesiones) {

        this.cuentas = cuentas;
        this.sesiones = sesiones;
    }

    @PostMapping("/registro")
    public ResponseEntity<CuentaService.Registro> registrar(
            @RequestBody EntradaRegistro datos) {

        try {

            var resultado = cuentas.registrar(
                    datos.usuario(),
                    datos.nombre(),
                    datos.correo(),
                    datos.clave());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .cacheControl(CacheControl.noStore())
                    .body(resultado);

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Usuario o correo registrado");
        }
    }

    @GetMapping("/perfil")
    public CuentaService.Perfil perfil(
            @RequestHeader(HttpHeaders.AUTHORIZATION)
            String cabecera) {

        return cuentas.consultar(usuario(cabecera));
    }

    @PutMapping("/perfil")
    public CuentaService.Perfil actualizar(
            @RequestHeader(HttpHeaders.AUTHORIZATION)
            String cabecera,
            @RequestBody EntradaPerfil datos) {

        try {

            return cuentas.actualizar(
                    usuario(cabecera),
                    datos.nombre(),
                    datos.correo());

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Correo registrado");
        }
    }

    @PostMapping("/codigo-recuperacion")
    public ResponseEntity<Map<String, String>> codigo(
            @RequestHeader(HttpHeaders.AUTHORIZATION)
            String cabecera,
            @RequestBody EntradaCodigo datos) {

        String codigo = cuentas.generarRecuperacion(
                usuario(cabecera),
                datos.claveActual());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of("codigoRecuperacion", codigo));
    }

    @PostMapping("/recuperar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recuperar(
            @RequestBody EntradaRecuperacion datos) {

        cuentas.recuperar(
                datos.usuario(),
                datos.codigo(),
                datos.nuevaClave());

        sesiones.cerrarSesiones(
                datos.usuario().trim()
                        .toLowerCase(Locale.ROOT));
    }

    private String usuario(String cabecera) {

        var identidad = sesiones.validar(cabecera);

        if (identidad == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        return identidad.usuario();
    }
}