package com.mcmovilcare.atenciones;

import static org.springframework.http.HttpStatus.*;

import java.time.*;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AtencionesService {

    private final AtencionesRepo repo;
    private final RestClient catalogo;
    private final EvidenciasService archivos;
    private final IdentidadActual identidad;

    public record EquipoRemoto(
            String id,
            String propietario) {}

    public AtencionesService(
            AtencionesRepo repo,
            @Value("${otro.url}") String url,
            EvidenciasService archivos,
            IdentidadActual identidad) {

        this.repo = repo;
        this.archivos = archivos;
        this.identidad = identidad;

        var factory =
                new org.springframework.http.client
                        .SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        catalogo = RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }

    public List<AtencionEntidad> todos() {

        if (identidad.esCliente()) {

            return repo.findByPropietarioOrderByIdDesc(
                    identidad.usuario());
        }

        return repo.findAll(
                org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort
                            .Direction.DESC, "id"));
    }

    public AtencionEntidad uno(Long id) {

        var atencion = repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                NOT_FOUND,
                                "Atencion no encontrada"));

        if (identidad.esCliente() &&
                !Objects.equals(
                        identidad.usuario(),
                        atencion.getPropietario())) {

            throw new ResponseStatusException(
                    NOT_FOUND,
                    "Atencion no encontrada");
        }

        return atencion;
    }

    public boolean enUso(String id) {

        if (identidad.esCliente()) {
            obtenerEquipo(id);
        }

        return repo.existsByEquipoId(id);
    }

    public AtencionEntidad guardar(
            Long id, AtencionEntrada datos) {

        boolean nueva = id == null;

        if (nueva && identidad.esTecnico()) {
            throw new ResponseStatusException(FORBIDDEN);
        }

        if (!nueva && identidad.esCliente()) {
            throw new ResponseStatusException(FORBIDDEN);
        }

        var atencion = nueva
                ? new AtencionEntidad()
                : uno(id);

        if (!nueva && !Objects.equals(
                atencion.getEquipoId(),
                datos.equipoId())) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "No se puede cambiar el equipo");
        }

        var equipo = obtenerEquipo(datos.equipoId());

        if (nueva && (equipo.propietario() == null ||
                      equipo.propietario().isBlank())) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "El equipo no tiene propietario");
        }

        if (identidad.esCliente() &&
                !Objects.equals(
                        identidad.usuario(),
                        equipo.propietario())) {

            throw new ResponseStatusException(NOT_FOUND);
        }

        fecha(datos.garantiaHasta());
        fecha(datos.mantenimiento());

        if (nueva) {

            atencion.setPropietario(equipo.propietario());
            atencion.setEquipoId(datos.equipoId());
            atencion.setAutorizacion("Pendiente");
        }

        if (!nueva) {
            validarEdicion(atencion, datos);
        }

        atencion.setTipoServicio(datos.tipoServicio());
        atencion.setDescripcion(datos.descripcion());
        atencion.setCorreoContacto(datos.correoContacto());

        if (nueva) {

            atencion.setEstado("Recibida");
            atencion.setImporte(0.0);
            atencion.setInforme("Pendiente");
            atencion.setGarantiaHasta("");
            atencion.setMantenimiento("");

        } else if (!identidad.esRecepcionista()) {

            boolean cambioImporte = !Objects.equals(
                    atencion.getImporte(),
                    datos.importe());

            if (cambioImporte) {
                atencion.setAutorizacion("Pendiente");
            }

            atencion.setEstado(datos.estado());
            atencion.setImporte(datos.importe());
            if ("Finalizada".equals(datos.estado())) {

                String anterior = atencion.getInforme();
                String informe = datos.informe();

                if (!informe.startsWith(anterior + "\n\nInforme final:\n")) {

                    informe = anterior +
                            "\n\nInforme final:\n" +
                            informe;
                }

                atencion.setInforme(informe);

            } else {

                atencion.setInforme(datos.informe());
            }
            atencion.setGarantiaHasta(datos.garantiaHasta());
            atencion.setMantenimiento(datos.mantenimiento());
        }

        if (!nueva && (identidad.esAdmin() || identidad.esTecnico())) {

            if (datos.evidencia() != null &&
                    !datos.evidencia().isBlank()) {

                archivos.leer(datos.evidencia());
            }

            atencion.setEvidencia(datos.evidencia());
        }

        atencion.getHistorial().add(
                Instant.now() + " | " +
                identidad.usuario() + " | " +
                (nueva ? "Creada" : "Actualizada") +
                " | " + atencion.getEstado());

        return repo.save(atencion);
    }

    private void validarEdicion(
            AtencionEntidad actual,
            AtencionEntrada datos) {

        if ("Finalizada".equals(actual.getEstado())) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "Las atenciones finalizadas son de solo consulta");
        }

        if (identidad.esTecnico() ||
                !"Recibida".equals(actual.getEstado())) {

            boolean cambioSolicitud =
                    !Objects.equals(
                            actual.getTipoServicio(),
                            datos.tipoServicio()) ||
                    !Objects.equals(
                            actual.getDescripcion(),
                            datos.descripcion()) ||
                    !Objects.equals(
                            actual.getCorreoContacto(),
                            datos.correoContacto());

            if (cambioSolicitud) {
                throw new ResponseStatusException(
                        FORBIDDEN,
                        "La solicitud original no puede modificarse en esta etapa");
            }
        }

        if (identidad.esRecepcionista()) {

            boolean cambioTecnico =
                    !Objects.equals(
                            actual.getEstado(), datos.estado()) ||
                    !Objects.equals(
                            actual.getImporte(), datos.importe()) ||
                    !Objects.equals(
                            actual.getInforme(), datos.informe()) ||
                    !Objects.equals(
                            Objects.toString(actual.getGarantiaHasta(), ""), Objects.toString(datos.garantiaHasta(), "")) ||
                    !Objects.equals(
                            Objects.toString(actual.getMantenimiento(), ""), Objects.toString(datos.mantenimiento(), "")) ||
                    !Objects.equals(
                            Objects.toString(actual.getEvidencia(), ""), Objects.toString(datos.evidencia(), ""));

            if (cambioTecnico) {
                throw new ResponseStatusException(
                        FORBIDDEN,
                        "Recepcion no puede modificar datos tecnicos");
            }
        }

        if ("Cotizada".equals(actual.getEstado()) &&
                "Aprobada".equals(actual.getAutorizacion()) &&
                (!Objects.equals(actual.getImporte(), datos.importe()) ||
                 !Objects.equals(actual.getInforme(), datos.informe()))) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "No se puede modificar una cotizacion aprobada");
        }

        String origen = actual.getEstado();
        String destino = datos.estado();

        boolean transicionValida =
                Objects.equals(origen, destino) ||
                switch (origen) {
                    case "Recibida" ->
                        Set.of("Diagnóstico", "Cotizada").contains(destino);
                    case "Diagnóstico" ->
                        "Cotizada".equals(destino);
                    case "Cotizada" ->
                        "En reparación".equals(destino);
                    case "En reparación" ->
                        "Finalizada".equals(destino);
                    default -> false;
                };

        if (!transicionValida) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "No se permite cambiar de " + origen + " a " + destino);
        }

        if (Set.of("En reparación", "Finalizada")
                .contains(datos.estado())) {

            if (!"Aprobada".equals(
                    actual.getAutorizacion()) ||
                !Objects.equals(
                    actual.getImporte(), datos.importe())) {

                throw new ResponseStatusException(
                        CONFLICT,
                        "La cotizacion debe estar aprobada");
            }
        }
    }

    public AtencionEntidad autorizar(
            Long id, AutorizacionEntrada datos) {

        if (!identidad.esCliente()) {
            throw new ResponseStatusException(FORBIDDEN);
        }

        var atencion = uno(id);

        if (!"Cotizada".equals(atencion.getEstado()) ||
                !"Pendiente".equals(
                        atencion.getAutorizacion())) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "No existe una cotizacion pendiente");
        }

        if (!Set.of("Aprobada", "Rechazada")
                .contains(datos.autorizacion())) {

            throw new ResponseStatusException(BAD_REQUEST);
        }

        atencion.setAutorizacion(datos.autorizacion());

        atencion.getHistorial().add(
                Instant.now() + " | " +
                identidad.usuario() +
                " | Autorizacion " + datos.autorizacion());

        return repo.save(atencion);
    }

    public void eliminar(Long id) {

        if (!identidad.esAdmin()) {
            throw new ResponseStatusException(FORBIDDEN);
        }

        var atencion = uno(id);

        if (!"Recibida".equals(atencion.getEstado())) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "No se puede eliminar una atencion con trabajo tecnico registrado");
        }

        repo.delete(atencion);
    }

    public byte[] leerEvidencia(String nombre) {

        if (identidad.esCliente() &&
                !repo.existsByEvidenciaAndPropietario(
                        nombre, identidad.usuario())) {

            throw new ResponseStatusException(NOT_FOUND);
        }

        return archivos.leer(nombre);
    }

    private EquipoRemoto obtenerEquipo(String id) {

        try {

            var equipo = catalogo.get()
                    .uri("/api/equipos/{id}", id)
                    .header(
                        "Authorization",
                        identidad.credencial())
                    .retrieve()
                    .body(EquipoRemoto.class);

            if (equipo == null) {
                throw new ResponseStatusException(NOT_FOUND);
            }

            return equipo;

        } catch (HttpClientErrorException.NotFound e) {

            throw new ResponseStatusException(
                    NOT_FOUND,
                    "Equipo no encontrado");

        } catch (HttpClientErrorException.Forbidden e) {

            throw new ResponseStatusException(FORBIDDEN);

        } catch (HttpClientErrorException.Unauthorized e) {

            throw new ResponseStatusException(UNAUTHORIZED);

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    SERVICE_UNAVAILABLE,
                    "Catalogo no disponible");
        }
    }

    private void fecha(String valor) {

        if (valor != null && !valor.isBlank()) {

            try {
                LocalDate.parse(valor);

            } catch (DateTimeException e) {

                throw new ResponseStatusException(
                        BAD_REQUEST,
                        "Fecha invalida: usa AAAA-MM-DD");
            }
        }
    }
}