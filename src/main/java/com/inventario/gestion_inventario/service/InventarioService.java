package com.inventario.gestion_inventario.service;

import com.inventario.gestion_inventario.model.*;
import com.inventario.gestion_inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final ProductoRepository productoRepository;
    private final SucursalRepository sucursalRepository;

    // Inyección de dependencias por constructor
    public InventarioService(InventarioRepository inventarioRepository,
                             MovimientoInventarioRepository movimientoRepository,
                             ProductoRepository productoRepository,
                             SucursalRepository sucursalRepository) {
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
        this.sucursalRepository = sucursalRepository;
    }

    /**
     * Registra un movimiento de inventario y actualiza el stock de forma segura y concurrente.
     */
    @Transactional
    public MovimientoInventario registrarMovimiento(Long productoId, Long sucursalId, TipoMovimiento tipo, 
                                                    Integer cantidad, String usuario, String motivo) {
        
        // 1. Validar que existan el producto y la sucursal
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + productoId));
        Sucursal sucursal = sucursalRepository.findById(sucursalId)
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada con ID: " + sucursalId));

        // 2. Buscar u obtener el registro de inventario (aquí actúa el Bloqueo Pesimista)
        Inventario inventario = inventarioRepository.findByProductoIdAndSucursalId(productoId, sucursalId)
                .orElseGet(() -> {
                    Inventario nuevoInventario = new Inventario();
                    nuevoInventario.setProducto(producto);
                    nuevoInventario.setSucursal(sucursal);
                    nuevoInventario.setCantidad(0);
                    return nuevoInventario;
                });

        // 3. Aplicar la lógica del negocio según el tipo de movimiento
        int nuevoStock = inventario.getCantidad();

        if (tipo == TipoMovimiento.ENTRADA) {
            nuevoStock += cantidad;
        } else if (tipo == TipoMovimiento.SALIDA) {
            if (inventario.getCantidad() < cantidad) {
                throw new RuntimeException("Stock insuficiente en esta sucursal. Disponible: " + inventario.getCantidad());
            }
            nuevoStock -= cantidad;
        } else if (tipo == TipoMovimiento.AJUSTE) {
            if (cantidad < 0) {
                throw new RuntimeException("La cantidad de un ajuste manual no puede ser negativa");
            }
            nuevoStock = cantidad;
        }

        // 4. Actualizar el stock en la tabla de inventarios
        inventario.setCantidad(nuevoStock);
        inventarioRepository.save(inventario);

        // 5. Verificar e imprimir alerta automática si cae por debajo del umbral mínimo
        if (nuevoStock < producto.getStockMinimo()) {
            System.out.println("⚠️ ALERTA DE STOCK MÍNIMO: El producto '" + producto.getNombre() + 
                               "' en la sucursal '" + sucursal.getNombre() + 
                               "' está por debajo del mínimo permitido. Stock actual: " + nuevoStock);
        }

        // 6. Guardar el registro histórico en movimientos_inventario para la trazabilidad
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProducto(producto);
        movimiento.setSucursal(sucursal);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setFechaMovimiento(LocalDateTime.now());
        movimiento.setUsuario(usuario);
        movimiento.setMotivo(motivo);

        return movimientoRepository.save(movimiento);
    }

    // Consulta consolidada de stock por producto
    public List<Inventario> obtenerStockPorProducto(Long productoId) {
        return inventarioRepository.findByProductoId(productoId);
    }
}