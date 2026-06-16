package controlador;

import modelo.Producto;
import modelo.Inventario;
import modelo.Venta;
import modelo.Reporte;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Clase GestorArchivos.
 * Maneja la lectura y escritura de datos en archivos TXT.
 * Aplica persistencia básica con archivos de texto.
 */
public class GestorArchivos {

    // Rutas de los archivos de datos (constantes finales)
    private static final String RUTA_PRODUCTOS = "datos/productos.txt";
    private static final String RUTA_VENTAS    = "datos/ventas.txt";

    /**
     * Guarda todos los productos del inventario en el archivo TXT.
     * Sobreescribe el archivo completo cada vez.
     */
    public static void guardarProductos(Inventario inventario) {
        try {
            // Crea la carpeta "datos" si no existe
            File carpeta = new File("datos");
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }

            BufferedWriter escritor = new BufferedWriter(new FileWriter(RUTA_PRODUCTOS));
            ArrayList<Producto> lista = inventario.getListaProductos();

            // Recorre la lista y escribe cada producto en una línea
            for (int i = 0; i < lista.size(); i++) {
                escritor.write(lista.get(i).toArchivo());
                escritor.newLine();
            }
            escritor.close();

        } catch (IOException e) {
            System.out.println("Error al guardar productos: " + e.getMessage());
        }
    }

    /**
     * Carga los productos desde el archivo TXT al inventario.
     * Cada línea tiene el formato: nombre;stock;precio
     */
    public static void cargarProductos(Inventario inventario) {
        File archivo = new File(RUTA_PRODUCTOS);
        if (!archivo.exists()) {
            return; // Si no existe el archivo, no carga nada
        }

        try {
            BufferedReader lector = new BufferedReader(new FileReader(RUTA_PRODUCTOS));
            String linea;

            // Lee línea por línea hasta el final del archivo
            while ((linea = lector.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    // Divide la línea por el separador ";"
                    String[] partes = linea.split(";");
                    if (partes.length == 3) {
                        String nombre = partes[0];
                        int stock    = Integer.parseInt(partes[1]);
                        double precio = Double.parseDouble(partes[2]);
                        inventario.agregarProducto(new Producto(nombre, stock, precio));
                    }
                }
            }
            lector.close();

        } catch (IOException e) {
            System.out.println("Error al cargar productos: " + e.getMessage());
        }
    }

    /**
     * Guarda el historial de ventas en el archivo TXT.
     * Agrega al final del archivo (modo append).
     */
    public static void guardarVenta(Venta venta) {
        try {
            File carpeta = new File("datos");
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }
            // "true" en FileWriter = modo append (agrega sin borrar)
            BufferedWriter escritor = new BufferedWriter(new FileWriter(RUTA_VENTAS, true));
            escritor.write(venta.toArchivo());
            escritor.newLine();
            escritor.close();

        } catch (IOException e) {
            System.out.println("Error al guardar venta: " + e.getMessage());
        }
    }

    /**
     * Carga las ventas del archivo TXT al objeto Reporte.
     * Formato: fecha;nombreProducto;cantidad;total
     */
    public static void cargarVentas(Reporte reporte, Inventario inventario) {
        File archivo = new File(RUTA_VENTAS);
        if (!archivo.exists()) {
            return;
        }

        try {
            BufferedReader lector = new BufferedReader(new FileReader(RUTA_VENTAS));
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    String[] partes = linea.split(";");
                    if (partes.length == 4) {
                        String fecha         = partes[0];
                        String nombreProducto = partes[1];
                        int cantidad         = Integer.parseInt(partes[2]);

                        // Busca el producto en el inventario para referenciar
                        Producto p = inventario.buscarProducto(nombreProducto);
                        if (p != null) {
                            Venta v = new Venta(p, cantidad, fecha);
                            reporte.agregarVenta(v);
                        }
                    }
                }
            }
            lector.close();

        } catch (IOException e) {
            System.out.println("Error al cargar ventas: " + e.getMessage());
        }
    }
}
