package com.mcmovilcare.atenciones;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AccesoFiltro extends OncePerRequestFilter {

    public record Identidad(String usuario, String rol) {}

    private final RestClient catalogo;

    public AccesoFiltro(@Value("${otro.url}") String url) {

        var factory =
                new org.springframework.http.client
                        .SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(2000);

        catalogo = RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest req,
            HttpServletResponse res,
            FilterChain chain)
            throws ServletException, IOException {

        String ruta = req.getRequestURI()
                .substring(req.getContextPath().length());

        String metodo = req.getMethod();

        if (ruta.equals("/api/salud")) {
            chain.doFilter(req, res);
            return;
        }

        res.setHeader("Cache-Control", "no-store");

        String credencial =
                req.getHeader("Authorization");

        if (credencial == null ||
                !credencial.startsWith("Bearer ")) {

            res.setStatus(401);
            return;
        }

        Identidad identidad;

        try {

            identidad = catalogo.get()
                    .uri("/api/sesion")
                    .header("Authorization", credencial)
                    .retrieve()
                    .body(Identidad.class);

        } catch (HttpClientErrorException.Unauthorized e) {

            res.setStatus(401);
            return;

        } catch (RestClientException e) {

            res.setStatus(503);
            return;
        }

        if (identidad == null ||
                identidad.usuario() == null ||
                identidad.rol() == null) {

            res.setStatus(503);
            return;
        }

        String rol = identidad.rol();

        if (!Set.of(
                "ADMIN",
                "CLIENTE",
                "TECNICO",
                "RECEPCIONISTA").contains(rol)) {

            res.setStatus(403);
            return;
        }

        req.setAttribute("usuario", identidad.usuario());
        req.setAttribute("rol", rol);

        boolean permitido = false;

        if (ruta.equals("/api/atenciones")) {

            permitido = metodo.equals("GET") ||
                    (metodo.equals("POST") &&
                     !rol.equals("TECNICO"));

        } else if (ruta.matches(
                "/api/atenciones/[0-9]+")) {

            permitido = switch (metodo) {

                case "GET" -> true;

                case "PUT" ->
                    rol.equals("ADMIN") ||
                    rol.equals("TECNICO") ||
                    rol.equals("RECEPCIONISTA");

                case "DELETE" ->
                    rol.equals("ADMIN");

                default -> false;
            };

        } else if (ruta.matches(
                "/api/atenciones/[0-9]+/autorizacion")) {

            permitido = metodo.equals("PATCH") &&
                    rol.equals("CLIENTE");

        } else if (ruta.equals("/api/evidencias")) {

            permitido = metodo.equals("POST") &&
                    !rol.equals("CLIENTE");

        } else if (ruta.startsWith("/api/evidencias/")) {

            permitido = metodo.equals("GET");

        } else if (ruta.matches(
                "/internal/equipos/[^/]+/en-uso")) {

            permitido = metodo.equals("GET");
        }

        if (!permitido) {
            res.setStatus(403);
            return;
        }

        chain.doFilter(req, res);
    }
}