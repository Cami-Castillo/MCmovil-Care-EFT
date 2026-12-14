package com.mcmovilcare.catalogo;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AccesoFiltro extends OncePerRequestFilter {

    private final SesionController sesiones;

    public AccesoFiltro(SesionController sesiones) {
        this.sesiones = sesiones;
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

        res.setHeader("Cache-Control", "no-store");

        boolean publica =
                ruta.equals("/api/salud") ||
                (metodo.equals("POST") &&
                    (ruta.equals("/api/sesion") ||
                     ruta.equals("/api/usuarios/registro") ||
                     ruta.equals("/api/usuarios/recuperar")));

        if (publica) {
            chain.doFilter(req, res);
            return;
        }

        var identidad = sesiones.validar(
                req.getHeader("Authorization"));

        if (identidad == null) {
            res.setStatus(401);
            return;
        }

        req.setAttribute("usuario", identidad.usuario());
        req.setAttribute("rol", identidad.rol());

        boolean cuentaPropia =
                ruta.equals("/api/sesion") ||
                ruta.equals("/api/usuarios/perfil") ||
                ruta.equals("/api/usuarios/codigo-recuperacion");

        if (cuentaPropia) {
            chain.doFilter(req, res);
            return;
        }

        boolean equipos =
                ruta.equals("/api/equipos") ||
                ruta.startsWith("/api/equipos/");

        String rol = identidad.rol();

        if (equipos) {

            boolean permitido = switch (rol) {

                case "ADMIN", "CLIENTE" ->
                    metodo.equals("GET") ||
                    metodo.equals("POST") ||
                    metodo.equals("PUT") ||
                    metodo.equals("DELETE");

                case "RECEPCIONISTA" ->
                    metodo.equals("GET") ||
                    metodo.equals("POST") ||
                    metodo.equals("PUT");

                case "TECNICO" ->
                    metodo.equals("GET");

                default -> false;
            };

            if (permitido) {
                chain.doFilter(req, res);
                return;
            }
        }

        res.setStatus(403);
    }
}