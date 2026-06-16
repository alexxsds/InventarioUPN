import modelo.Producto;
import modelo.Inventario;
import modelo.Venta;
import modelo.Reporte;
import modelo.Administrador;
import modelo.Cajero;
import modelo.EncargadoAlmacen;
import modelo.Persona;
import controlador.GestorArchivos;

import java.util.Scanner;
import java.time.LocalDate;

/**
 * Clase principal del Sistema de Control de Inventarios.
 * Vista en consola: toda la interaccion se realiza por System.out / Scanner.
 * El modelo (Producto, Inventario, Venta, Reporte, etc.) no se modifica.
 *
 * Demuestra: herencia, polimorfismo, abstraccion, interfaces, composicion y agregacion.
 */
public class Main {

    // ── Objetos globales del sistema ──────────────────────────────────────────
    static Inventario inventario = new Inventario();
    static Reporte    reporte    = new Reporte();
    static Scanner    sc         = new Scanner(System.in);
    static Persona    usuarioActivo = null;   // polimorfismo: Administrador / Cajero / EncargadoAlmacen

    // ── Usuarios registrados (hardcodeados para la demo) ──────────────────────
    static Persona[] usuarios = {
        new Administrador("Jose Carranza",    "admin",    "1234"),
        new Cajero("Jair Goyoneche",          "cajero",   "5678"),
        new EncargadoAlmacen("Harley Jara",   "almacen",  "9999")
    };

    // ─────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        // Carga datos persistidos de archivos TXT
        GestorArchivos.cargarProductos(inventario);
        GestorArchivos.cargarVentas(reporte, inventario);

        imprimirBienvenida();

        // ── LOGIN ─────────────────────────────────────────────────────────────
        usuarioActivo = login();
        if (usuarioActivo == null) {
            System.out.println("\nAcceso denegado. Cerrando sistema.");
            return;
        }

        // ── MENU PRINCIPAL ────────────────────────────────────────────────────
        boolean salir = false;
        while (!salir) {
            imprimirMenu();
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1": registrarProducto();  break;
                case "2": actualizarStock();     break;
                case "3": buscarProducto();      break;
                case "4": registrarVenta();      break;
                case "5": verReporteInventario();break;
                case "6": verReporteVentas();    break;
                case "0":
                    salir = true;
                    System.out.println("\nSesion cerrada. Hasta luego, " + usuarioActivo.getNombre() + ".");
                    break;
                default:
                    System.out.println("  [!] Opcion invalida. Intente de nuevo.");
            }
        }

        sc.close();
    }

    // ═════════════════════════════════════════════════════════════════════════
    // LOGIN
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Solicita usuario y contrasena. Retorna la Persona autenticada o null.
     * Demuestra polimorfismo: el objeto retornado puede ser Admin / Cajero / EncAlmacen.
     */
    static Persona login() {
        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║         INICIO DE SESION         ║");
        System.out.println("╚══════════════════════════════════╝");

        for (int intento = 1; intento <= 3; intento++) {
            System.out.print("  Usuario   : ");
            String user = sc.nextLine().trim();
            System.out.print("  Contrasena: ");
            String pass = sc.nextLine().trim();

            // Recorre el arreglo de usuarios (polimorfismo: getRol() distinto en cada uno)
            for (Persona p : usuarios) {
                if (p.getUsuario().equals(user) && p.getContrasena().equals(pass)) {
                    System.out.println("\n  Bienvenido, " + p.getNombre() + " [" + p.getRol() + "]");
                    separador();
                    return p;
                }
            }
            System.out.println("  [!] Credenciales incorrectas. Intento " + intento + "/3\n");
        }
        return null;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // MENU
    // ═════════════════════════════════════════════════════════════════════════

    static void imprimirMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║   SISTEMA DE CONTROL DE INVENTARIOS  ║");
        System.out.println("║   Usuario: " + padDerecha(usuarioActivo.getNombre(), 25) + "║");
        System.out.println("║   Rol    : " + padDerecha(usuarioActivo.getRol(), 25)    + "║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Registrar producto               ║");
        System.out.println("║  2. Actualizar stock                 ║");
        System.out.println("║  3. Buscar producto                  ║");
        System.out.println("║  4. Registrar venta                  ║");
        System.out.println("║  5. Ver reporte de inventario        ║");
        System.out.println("║  6. Ver reporte de ventas            ║");
        System.out.println("║  0. Cerrar sesion                    ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("  Opcion: ");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // RF-01: REGISTRAR PRODUCTO
    // ═════════════════════════════════════════════════════════════════════════

    static void registrarProducto() {
        // Solo el Administrador puede registrar productos (RN-01)
        if (!(usuarioActivo instanceof Administrador)) {
            System.out.println("\n  [!] Solo el Administrador puede registrar productos.");
            return;
        }

        System.out.println("\n── REGISTRAR PRODUCTO ──────────────────");
        System.out.print("  Nombre  : ");
        String nombre = sc.nextLine().trim();

        if (nombre.isEmpty()) {
            System.out.println("  [!] El nombre no puede estar vacio.");
            return;
        }

        System.out.print("  Stock   : ");
        int stock;
        try { stock = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  [!] Stock invalido."); return; }

        System.out.print("  Precio  : ");
        double precio;
        try { precio = Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  [!] Precio invalido."); return; }

        // Crea el producto y lo agrega al inventario (Composicion)
        Producto nuevo = new Producto(nombre, stock, precio);
        boolean ok = inventario.agregarProducto(nuevo);

        if (ok) {
            GestorArchivos.guardarProductos(inventario);   // Persiste en TXT
            System.out.println("\n  [OK] Producto registrado correctamente.");
            System.out.println("       " + nuevo);
        } else {
            System.out.println("\n  [!] Ya existe un producto con ese nombre.");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // RF-02: ACTUALIZAR STOCK
    // ═════════════════════════════════════════════════════════════════════════

    static void actualizarStock() {
        // Solo Administrador o EncargadoAlmacen (RN-02)
        if (!(usuarioActivo instanceof Administrador) &&
            !(usuarioActivo instanceof EncargadoAlmacen)) {
            System.out.println("\n  [!] No tiene permiso para actualizar stock.");
            return;
        }

        System.out.println("\n── ACTUALIZAR STOCK ────────────────────");
        System.out.print("  Nombre del producto: ");
        String nombre = sc.nextLine().trim();

        Producto p = inventario.buscarProducto(nombre);
        if (p == null) {
            System.out.println("  [!] Producto no encontrado.");
            return;
        }

        System.out.println("  Stock actual: " + p.getStock());
        System.out.print("  Nuevo stock : ");
        int nuevoStock;
        try { nuevoStock = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  [!] Valor invalido."); return; }

        // Regla de negocio RN-02: no se permiten negativos (setStock ya lo valida)
        if (nuevoStock < 0) {
            System.out.println("  [!] El stock no puede ser negativo.");
            return;
        }

        boolean ok = inventario.actualizarStock(nombre, nuevoStock);
        if (ok) {
            GestorArchivos.guardarProductos(inventario);
            System.out.println("  [OK] Stock actualizado a " + nuevoStock + " unidades.");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // RF-03: BUSCAR PRODUCTO
    // ═════════════════════════════════════════════════════════════════════════

    static void buscarProducto() {
        System.out.println("\n── BUSCAR PRODUCTO ─────────────────────");
        System.out.print("  Nombre: ");
        String nombre = sc.nextLine().trim();

        // Busca en el inventario (metodo de Inventario)
        Producto p = inventario.buscarProducto(nombre);

        if (p != null) {
            System.out.println("\n  Producto encontrado:");
            System.out.println("  ┌─────────────────────────────────┐");
            System.out.println("  │ Nombre : " + padDerecha(p.getNombre(), 23) + "│");
            System.out.println("  │ Stock  : " + padDerecha(String.valueOf(p.getStock()), 23) + "│");
            System.out.println("  │ Precio : S/. " + padDerecha(String.format("%.2f", p.getPrecio()), 20) + "│");
            System.out.println("  └─────────────────────────────────┘");
        } else {
            System.out.println("  [!] Producto no encontrado.");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // RF-04: REGISTRAR VENTA
    // ═════════════════════════════════════════════════════════════════════════

    static void registrarVenta() {
        // Solo Administrador o Cajero pueden vender (RN-04)
        if (!(usuarioActivo instanceof Administrador) &&
            !(usuarioActivo instanceof Cajero)) {
            System.out.println("\n  [!] No tiene permiso para registrar ventas.");
            return;
        }

        System.out.println("\n── REGISTRAR VENTA ─────────────────────");
        System.out.print("  Nombre del producto: ");
        String nombre = sc.nextLine().trim();

        // Busca el producto (Agregacion: Venta referencia a Producto)
        Producto p = inventario.buscarProducto(nombre);
        if (p == null) {
            System.out.println("  [!] Producto no encontrado.");
            return;
        }

        System.out.println("  Stock disponible: " + p.getStock());
        System.out.print("  Cantidad        : ");
        int cantidad;
        try { cantidad = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  [!] Cantidad invalida."); return; }

        // reducirStock valida internamente si hay stock suficiente (RN-04)
        boolean ok = p.reducirStock(cantidad);

        if (ok) {
            String fecha = LocalDate.now().toString();
            Venta venta = new Venta(p, cantidad, fecha);   // Agregacion
            reporte.agregarVenta(venta);

            GestorArchivos.guardarProductos(inventario);
            GestorArchivos.guardarVenta(venta);

            System.out.println("\n  [OK] Venta registrada exitosamente.");
            System.out.println("       " + venta);
        } else {
            System.out.println("\n  [!] Stock insuficiente. Venta cancelada.");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // RF-05: REPORTE DE INVENTARIO
    // ═════════════════════════════════════════════════════════════════════════

    static void verReporteInventario() {
        System.out.println();
        // Llama a generarReporte() de Inventario (implementa interfaz Reportable)
        System.out.println(inventario.generarReporte());
    }

    // ═════════════════════════════════════════════════════════════════════════
    // RF-06: REPORTE DE VENTAS
    // ═════════════════════════════════════════════════════════════════════════

    static void verReporteVentas() {
        System.out.println();
        // Llama a generarReporte() de Reporte (tambien implementa Reportable)
        // Polimorfismo: mismo metodo, distinto comportamiento segun la clase
        System.out.println(reporte.generarReporte());
    }

    // ═════════════════════════════════════════════════════════════════════════
    // UTILIDADES DE VISTA
    // ═════════════════════════════════════════════════════════════════════════

    static void imprimirBienvenida() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║                                          ║");
        System.out.println("║   SISTEMA DE CONTROL DE INVENTARIOS      ║");
        System.out.println("║   Optimización para pequeños negocios    ║");
        System.out.println("║   Universidad Privada del Norte - 2026   ║");
        System.out.println("║                                          ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println();
    }

    static void separador() {
        System.out.println("────────────────────────────────────────────");
    }

    /** Rellena un texto con espacios a la derecha hasta la longitud indicada. */
    static String padDerecha(String texto, int longitud) {
        if (texto.length() >= longitud) return texto.substring(0, longitud);
        StringBuilder sb = new StringBuilder(texto);
        while (sb.length() < longitud) sb.append(' ');
        return sb.toString();
    }
}
