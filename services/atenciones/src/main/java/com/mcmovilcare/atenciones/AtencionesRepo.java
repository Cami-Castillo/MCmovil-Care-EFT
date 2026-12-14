package com.mcmovilcare.atenciones;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtencionesRepo
        extends JpaRepository<AtencionEntidad, Long> {

    boolean existsByEquipoId(String equipoId);

    List<AtencionEntidad> findByPropietarioOrderByIdDesc(
            String propietario);

    boolean existsByEvidenciaAndPropietario(
            String evidencia,
            String propietario);
}