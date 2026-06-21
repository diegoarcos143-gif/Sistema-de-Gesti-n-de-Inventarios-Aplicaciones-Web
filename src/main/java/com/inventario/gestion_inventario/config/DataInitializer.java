package com.inventario.gestion_inventario.config;

import com.inventario.gestion_inventario.model.*;
import com.inventario.gestion_inventario.repository.*;
import com.inventario.gestion_inventario.service.InventarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final SucursalRepository sucursalRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final InventarioService inventarioService;

    public DataInitializer(CategoriaRepository categoriaRepository,
                           SucursalRepository sucursalRepository,
                           ProductoRepository productoRepository,
                           InventarioRepository inventarioRepository,
                           InventarioService inventarioService) {
        this.categoriaRepository = categoriaRepository;
        this.sucursalRepository = sucursalRepository;
        this.productoRepository = productoRepository;
        this.inventarioRepository = inventarioRepository;
        this.inventarioService = inventarioService;
    }

    @Override
    public void run(String... args) throws Exception {
        // Evitar duplicar datos si ya existen en MySQL
        if (categoriaRepository.count() > 0) {
            System.out.println("🌱 La base de datos ya contiene datos de prueba.");
            return;
        }

        System.out.println("⏳ Cargando datos de prueba obligatorios en MySQL...");

        // 1. Crear Categorías
        Categoria electro = new Categoria(); electro.setNombre("Electrónica"); electro.setDescripcion("Dispositivos y gadgets");
        Categoria hogar = new Categoria(); hogar.setNombre("Hogar"); hogar.setDescripcion("Artículos para casa y cocina");
        Categoria deportes = new Categoria(); deportes.setNombre("Deportes"); deportes.setDescripcion("Ropa y accesorios deportivos");
        
        categoriaRepository.save(electro);
        categoriaRepository.save(hogar);
        categoriaRepository.save(deportes);

        // 2. Crear las 3 Sucursales Obligatorias
        Sucursal sucNorte = new Sucursal(); sucNorte.setNombre("Sucursal Norte"); sucNorte.setDireccion("Av. Central 456"); sucNorte.setTelefono("555-0101");
        Sucursal sucCentro = new Sucursal(); sucCentro.setNombre("Sucursal Centro"); sucCentro.setDireccion("Calle Mayor 789"); sucCentro.setTelefono("555-0202");
        Sucursal sucSur = new Sucursal(); sucSur.setNombre("Sucursal Sur"); sucSur.setDireccion("Paseo del Sur 101"); sucSur.setTelefono("555-0303");

        sucursalRepository.save(sucNorte);
        sucursalRepository.save(sucCentro);
        sucursalRepository.save(sucSur);

        // 3. Crear un set de más de 20 Productos
        List<Producto> listaProductos = new ArrayList<>();
        
        // Productos de Electrónica (8)
        listaProductos.add(crearProducto("Laptop Pro 15", "Laptop de alta gama", 1200.0, 5, electro));
        listaProductos.add(crearProducto("Smartphone X", "Teléfono inteligente OLED", 800.0, 8, electro));
        listaProductos.add(crearProducto("Auriculares Bluetooth", "Cancelación de ruido", 150.0, 10, electro));
        listaProductos.add(crearProducto("Monitor 4K 27'", "Monitor para diseño", 350.0, 4, electro));
        listaProductos.add(crearProducto("Teclado Mecánico", "Switches de respuesta rápida", 90.0, 6, electro));
        listaProductos.add(crearProducto("Mouse Ergonómico", "Inalámbrico recargable", 50.0, 7, electro));
        listaProductos.add(crearProducto("Tablet 10 pulg", "Ideal para estudio", 250.0, 5, electro));
        listaProductos.add(crearProducto("Cargador Rápido", "Carga inteligente 65W", 30.0, 15, electro));

        // Productos de Hogar (7)
        listaProductos.add(crearProducto("Cafetera Espresso", "Presión de 15 bares", 180.0, 3, hogar));
        listaProductos.add(crearProducto("Aspiradora Robot", "Navegación inteligente", 299.0, 4, hogar));
        listaProductos.add(crearProducto("Licuadora de Alta Potencia", "Cuchillas de acero", 85.0, 6, hogar));
        listaProductos.add(crearProducto("Juego de Ollas 10 pzas", "Aluminio antiadherente", 120.0, 5, hogar));
        listaProductos.add(crearProducto("Lámpara de Escritorio LED", "Brillo regulable", 35.0, 10, hogar));
        listaProductos.add(crearProducto("Silla Ergonómica", "Soporte lumbar ajustable", 210.0, 4, hogar));
        listaProductos.add(crearProducto("Microondas Digital", "Capacidad de 20L", 110.0, 5, hogar));

        // Productos de Deportes (6)
        listaProductos.add(crearProducto("Balón de Fútbol N5", "Cuero sintético oficial", 25.0, 12, deportes));
        listaProductos.add(crearProducto("Mano de Mancuernas 10kg", "Pesas de neopreno", 45.0, 8, deportes));
        listaProductos.add(crearProducto("Tapete de Yoga Antideslizante", "Grosor de 6mm", 20.0, 10, deportes));
        listaProductos.add(crearProducto("Bicicleta de Montaña", "21 velocidades, Rin 29", 450.0, 2, deportes));
        listaProductos.add(crearProducto("Termo Deportivo 1L", "Acero inoxidable térmico", 18.0, 15, deportes));
        listaProductos.add(crearProducto("Cuerda para Saltar", "Con contador digital", 12.0, 20, deportes));

        productoRepository.saveAll(listaProductos);

        // 4. Registrar Stock Inicial usando el Servicio Transaccional
        // Poblaremos inventarios en las diferentes sucursales para simular un ambiente real
        System.out.println("📦 Registrando movimientos iniciales de stock...");
        
        for (int i = 0; i < listaProductos.size(); i++) {
            Producto prod = listaProductos.get(i);
            
            // Distribuir el inventario de manera variada entre las tres sucursales
            if (i % 3 == 0) {
                inventarioService.registrarMovimiento(prod.getId(), sucNorte.getId(), TipoMovimiento.ENTRADA, 15, "SISTEMA", "Carga inicial de inventario");
                inventarioService.registrarMovimiento(prod.getId(), sucCentro.getId(), TipoMovimiento.ENTRADA, 5, "SISTEMA", "Carga inicial de inventario");
            } else if (i % 3 == 1) {
                inventarioService.registrarMovimiento(prod.getId(), sucCentro.getId(), TipoMovimiento.ENTRADA, 20, "SISTEMA", "Carga inicial de inventario");
                inventarioService.registrarMovimiento(prod.getId(), sucSur.getId(), TipoMovimiento.ENTRADA, 8, "SISTEMA", "Carga inicial de inventario");
            } else {
                inventarioService.registrarMovimiento(prod.getId(), sucSur.getId(), TipoMovimiento.ENTRADA, 25, "SISTEMA", "Carga inicial de inventario");
                // Provocamos deliberadamente un caso de alerta de stock mínimo en Sucursal Norte (Carga de solo 2 unidades cuando el mínimo es superior)
                inventarioService.registrarMovimiento(prod.getId(), sucNorte.getId(), TipoMovimiento.ENTRADA, 1, "SISTEMA", "Ajuste de stock inicial bajo");
            }
        }

        System.out.println("✅ ¡Base de datos cargada con éxito! 3 sucursales, 3 categorías y " + listaProductos.size() + " productos listos.");
    }

    private Producto crearProducto(String nombre, String desc, Double precio, Integer min, Categoria cat) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(desc);
        p.setPrecio(precio);
        p.setStockMinimo(min);
        p.setCategoria(cat);
        return p;
    }
}