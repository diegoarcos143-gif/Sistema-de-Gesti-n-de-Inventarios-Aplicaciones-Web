package com.inventario.gestion_inventario.repository;

import com.inventario.gestion_inventario.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {
    
    // Eliminamos los @Lock conflictivos para usar bloqueo optimista por atributo
    Optional<Inventario> findByProductoIdAndSucursalId(Long productoId, Long sucursalId);
    
    List<Inventario> findByProductoId(Long productoId);
}