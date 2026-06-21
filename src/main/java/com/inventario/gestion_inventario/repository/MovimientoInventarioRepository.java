package com.inventario.gestion_inventario.repository;

import com.inventario.gestion_inventario.model.MovimientoInventario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    // Query optimizada para ignorar filtros de fecha si vienen vacíos (NULL)
    @Query("SELECT m FROM MovimientoInventario m WHERE " +
           "(:productoId IS NULL OR m.producto.id = :productoId) AND " +
           "(:sucursalId IS NULL OR m.sucursal.id = :sucursalId) AND " +
           "(cast(:fechaInicio as timestamp) IS NULL OR m.fechaMovimiento >= :fechaInicio) AND " +
           "(cast(:fechaFin as timestamp) IS NULL OR m.fechaMovimiento <= :fechaFin)")
    Page<MovimientoInventario> buscarMovimientosFiltrados(
            @Param("productoId") Long productoId,
            @Param("sucursalId") Long sucursalId,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin,
            Pageable pageable);
}