package com.mcmovilcare.catalogo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquiposRepo
        extends JpaRepository<EquipoEntidad, String> {

    List<EquipoEntidad> findByPropietarioOrderByNombreAsc(
            String propietario);
}