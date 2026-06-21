package com.inventario.gestion_inventario.controller;

import com.inventario.gestion_inventario.model.MovimientoInventario;
import com.inventario.gestion_inventario.repository.MovimientoInventarioRepository;
import com.inventario.gestion_inventario.repository.ProductoRepository;
import com.inventario.gestion_inventario.repository.SucursalRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class MovimientoController {

    private final MovimientoInventarioRepository movimientoRepository;
    private final ProductoRepository productoRepository;
    private final SucursalRepository sucursalRepository;

    public MovimientoController(MovimientoInventarioRepository movimientoRepository,
                                ProductoRepository productoRepository,
                                SucursalRepository sucursalRepository) {
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
        this.sucursalRepository = sucursalRepository;
    }

    /**
     * Muestra la tabla de movimientos con filtros y paginación (Petición de la interfaz).
     */
    @GetMapping("/movimientos")
    public String listarMovimientos(
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long sucursalId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        // Configuramos la paginación de 10 registros por página ordenados por fecha descendente
        Pageable pageable = PageRequest.of(page, 10, Sort.by("fechaMovimiento").descending());
        
        Page<MovimientoInventario> paginaMovimientos = movimientoRepository.buscarMovimientosFiltrados(
                productoId, sucursalId, fechaInicio, fechaFin, pageable);

        // Enviamos los datos y catálogos a la vista de Thymeleaf
        model.addAttribute("movimientos", paginaMovimientos.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", paginaMovimientos.getTotalPages());
        model.addAttribute("productos", productoRepository.findAll());
        model.addAttribute("sucursales", sucursalRepository.findAll());
        
        // Mantener los filtros aplicados en la vista
        model.addAttribute("productoId", productoId);
        model.addAttribute("sucursalId", sucursalId);
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);

        return "movimientos-lista"; // Apunta al archivo HTML que haremos en el próximo paso
    }

    /**
     * Exporta el reporte filtrado directamente a un archivo descargable CSV.
     */
    @GetMapping("/movimientos/exportar-csv")
    public void exportarA_CSV(
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long sucursalId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            HttpServletResponse response) throws IOException {

        // Configurar los encabezados de respuesta del navegador para descarga de archivos
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=reporte-movimientos.csv");

        // Traemos todos los datos filtrados sin paginar para el reporte completo
        Pageable sinPaginacion = PageRequest.of(0, Integer.MAX_VALUE, Sort.by("fechaMovimiento").descending());
        List<MovimientoInventario> movimientos = movimientoRepository.buscarMovimientosFiltrados(
                productoId, sucursalId, fechaInicio, fechaFin, sinPaginacion).getContent();

        // Escribir el contenido del CSV
        PrintWriter writer = response.getWriter();
        // BOM UTF-8 para que Excel reconozca las tildes y caracteres especiales correctamente
        writer.write('\ufeff'); 
        writer.println("ID,Fecha,Producto,Sucursal,Tipo,Cantidad,Usuario,Motivo");

        for (MovimientoInventario m : movimientos) {
            writer.println(String.format("%d,%s,%s,%s,%s,%d,%s,%s",
                    m.getId(),
                    m.getFechaMovimiento(),
                    m.getProducto().getNombre(),
                    m.getSucursal().getNombre(),
                    m.getTipo().toString(),
                    m.getCantidad(),
                    m.getUsuario(),
                    m.getMotivo()
            ));
        }
        writer.flush();
        writer.close();
    }
}