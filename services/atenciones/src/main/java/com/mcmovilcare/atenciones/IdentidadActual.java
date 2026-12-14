package com.mcmovilcare.atenciones;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Component
public class IdentidadActual {

    private ServletRequestAttributes contexto() {

        var contexto = RequestContextHolder
                .getRequestAttributes();

        if (!(contexto instanceof ServletRequestAttributes)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        return (ServletRequestAttributes) contexto;
    }

    public String usuario() {
        return (String) contexto()
                .getRequest().getAttribute("usuario");
    }

    public String rol() {
        return (String) contexto()
                .getRequest().getAttribute("rol");
    }

    public boolean esCliente() {
        return "CLIENTE".equals(rol());
    }

    public boolean esAdmin() {
        return "ADMIN".equals(rol());
    }

    public boolean esTecnico() {
        return "TECNICO".equals(rol());
    }

    public boolean esRecepcionista() {
        return "RECEPCIONISTA".equals(rol());
    }

    public String credencial() {
        return contexto().getRequest()
                .getHeader("Authorization");
    }
}