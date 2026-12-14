package com.mcmovilcare.catalogo;

import static org.springframework.http.HttpStatus.*;

import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CatalogoService {

    private final EquiposRepo repo;
    private final UsuariosRepo usuarios;
    private final IdentidadActual identidad;
    private final RestClient otro;

    public CatalogoService(
            EquiposRepo repo,
            UsuariosRepo usuarios,
            IdentidadActual identidad,
            @Value("${otro.url}") String url) {

        this.repo = repo;
        this.usuarios = usuarios;
        this.identidad = identidad;

        var factory =
                new org.springframework.http.client
                        .SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        otro = RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }

    public List<EquipoEntidad> todos() {

        if (identidad.esCliente()) {

            return repo
                    .findByPropietarioOrderByNombreAsc(
                            identidad.usuario());
        }

        return repo.findAll(
                org.springframework.data.domain.Sort.by("nombre"));
    }

    public EquipoEntidad uno(String id) {

        var equipo = repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                NOT_FOUND,
                                "Equipo no encontrado"));

        if (identidad.esCliente() &&
                !Objects.equals(
                        identidad.usuario(),
                        equipo.getPropietario())) {

            throw new ResponseStatusException(
                    NOT_FOUND,
                    "Equipo no encontrado");
        }

        return equipo;
    }

    public EquipoEntidad guardar(
            String id, EquipoEntrada datos) {

        if (!identidad.esAdmin() &&
                !identidad.esRecepcionista() &&
                !identidad.esCliente()) {

            throw new ResponseStatusException(FORBIDDEN);
        }

        boolean nuevo = id == null;

        var equipo = nuevo
                ? new EquipoEntidad()
                : uno(id);

        if (nuevo) {

            equipo.setId(UUID.randomUUID().toString());

            if (identidad.esCliente()) {

                equipo.setPropietario(
                        identidad.usuario());

            } else {

                equipo.setPropietario(
                        validarPropietario(
                                datos.propietario()));
            }

        } else if (!identidad.esCliente() &&
                datos.propietario() != null) {

            String propietario =
                    validarPropietario(
                            datos.propietario());

            if (!Objects.equals(
                    equipo.getPropietario(),
                    propietario)) {

                if (enUso(id)) {
                    throw new ResponseStatusException(
                            CONFLICT,
                            "El equipo tiene atenciones");
                }

                equipo.setPropietario(propietario);
            }
        }

        equipo.setNombre(datos.nombre().trim());
        equipo.setMarca(datos.marca().trim());
        equipo.setModelo(datos.modelo().trim());
        equipo.setNumeroSerie(datos.numeroSerie().trim());

        if (identidad.esCliente()) {

            if (nuevo) {
                equipo.setEstado("Recibido");
                equipo.setDiagnostico("Pendiente");
            }

        } else {

            equipo.setEstado(datos.estado());
            equipo.setDiagnostico(
                    datos.diagnostico().trim());
        }

        return repo.save(equipo);
    }

    public void eliminar(String id) {

        if (!identidad.esAdmin() &&
                !identidad.esCliente()) {

            throw new ResponseStatusException(FORBIDDEN);
        }

        var equipo = uno(id);

        if (enUso(id)) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "El equipo tiene atenciones");
        }

        repo.delete(equipo);
    }

    private boolean enUso(String id) {

        try {

            return Boolean.TRUE.equals(
                    otro.get()
                        .uri("/internal/equipos/{id}/en-uso", id)
                        .header(
                            "Authorization",
                            identidad.credencial())
                        .retrieve()
                        .body(Boolean.class));

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    SERVICE_UNAVAILABLE,
                    "No se pudo verificar atenciones");
        }
    }

    private String validarPropietario(String usuario) {

        if (usuario == null || usuario.isBlank()) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Debe indicar un propietario");
        }

        String nombre = usuario.trim()
                .toLowerCase(Locale.ROOT);

        return usuarios.findById(nombre)
                .filter(UsuarioEntidad::isActivo)
                .filter(u -> u.getRol() == Rol.CLIENTE)
                .map(UsuarioEntidad::getUsuario)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                BAD_REQUEST,
                                "Cliente no valido"));
    }
}