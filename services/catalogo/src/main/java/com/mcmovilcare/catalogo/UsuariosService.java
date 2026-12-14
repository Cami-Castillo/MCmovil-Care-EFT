package com.mcmovilcare.catalogo;

import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuariosService {

    private final UsuariosRepo repository;
    private final ClaveSegura claves;

    public UsuariosService(
            UsuariosRepo repository,
            ClaveSegura claves) {

        this.repository = repository;
        this.claves = claves;
    }

    public Optional<UsuarioEntidad> buscar(String usuario) {

        if (usuario == null) {
            return Optional.empty();
        }

        return repository.findById(
                usuario.trim().toLowerCase(Locale.ROOT));
    }

    public Optional<UsuarioEntidad> autenticar(
            String usuario, String clave) {

        if (clave == null || clave.length() > 128) {
            return Optional.empty();
        }

        return buscar(usuario)
                .filter(UsuarioEntidad::isActivo)
                .filter(u -> claves.verificar(
                        clave, u.getClaveHash()));
    }

    @Transactional
    public void crearInicial(
            String usuario,
            String nombre,
            String correo,
            String clave,
            Rol rol) {

        if (!repository.existsById(usuario)) {

            var cuenta = new UsuarioEntidad(
                    usuario,
                    nombre,
                    correo,
                    claves.codificar(clave),
                    rol);

            repository.save(cuenta);
        }
    }
}