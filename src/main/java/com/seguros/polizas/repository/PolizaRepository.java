package com.seguros.polizas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.seguros.polizas.domain.EstadoPoliza;
import com.seguros.polizas.domain.Poliza;
import com.seguros.polizas.domain.TipoPoliza;

public interface PolizaRepository extends JpaRepository<Poliza, Long> {

    /**
     * Filtro por tipo y estado donde ambos son opcionales: un parámetro nulo no restringe.
     * Evita tener que combinar tres queries derivadas distintas en el servicio.
     */
    @Query("""
            select p from Poliza p
            where (:tipo is null or p.tipo = :tipo)
              and (:estado is null or p.estado = :estado)
            order by p.id
            """)
    List<Poliza> buscarPorTipoYEstado(@Param("tipo") TipoPoliza tipo, @Param("estado") EstadoPoliza estado);
}
