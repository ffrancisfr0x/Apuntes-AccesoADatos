package inventario;

import inventario.data.DatosIniciales;
import inventario.model.Producto;
import inventario.service.InventarioService;

import java.util.Locale;

/*
 *  PRESENTACIÓN · Main: llama al service e imprime. No calcula nada.
 *  (Para ver cada concepto por separado, ejecuta los archivos de teoria/.)
 */
public class Main {

    public static void main(String[] args) {
        InventarioService service = new InventarioService(DatosIniciales.productos());

        System.out.println("=== CATÁLOGO ===");
        service.listar().forEach(Main::imprimir);

        System.out.println("\nAgotados: " + service.agotados().stream().map(Producto::nombre).toList());
        System.out.println("Más caro: " + service.masCaro().map(Producto::nombre).orElse("(ninguno)"));
        System.out.printf(Locale.ROOT, "Valor total: %.2f € · precio medio: %.2f €%n", service.valorTotal(), service.precioMedio());
        System.out.println("Por categoría: " + service.contarPorCategoria());
        System.out.println("Valor por categoría: " + service.valorPorCategoria());
        System.out.println("Nombres: " + service.nombres());

        System.out.println("\n=== VENTAS ===");
        try {
            Producto p = service.vender("teclado", 3);
            System.out.println("Vendidas 3 uds de Teclado. Quedan " + p.stock());
            service.vender("Portátil", 5);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void imprimir(Producto p) {
        System.out.printf(Locale.ROOT, "%-9s %-12s %8.2f € %3d uds%n", p.nombre(), p.categoria(), p.precio(), p.stock());
    }
}
