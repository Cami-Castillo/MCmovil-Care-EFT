package com.mcmovilcare.catalogo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuariosService usuarios;
    private final Environment env;

    public DatosIniciales(
            UsuariosService usuarios,
            Environment env) {

        this.usuarios = usuarios;
        this.env = env;
    }

    @Override
    public void run(String... args) {

        crear("admin", "Administrador", Rol.ADMIN);
        crear("recepcionista", "Recepcionista", Rol.RECEPCIONISTA);
        crear("tecnico", "Tecnico", Rol.TECNICO);
        crear("cliente", "Cliente", Rol.CLIENTE);
    }

    private void crear(
            String usuario,
            String nombre,
            Rol rol) {

        String clave = env.getProperty(
                "MCCARE_CLAVE_" + rol.name());

        if (clave != null &&
                clave.length() >= 8 &&
                clave.length() <= 128) {

            usuarios.crearInicial(
                    usuario,
                    nombre,
                    usuario + "@mcmovilcare.example",
                    clave,
                    rol);
        }
    }
}