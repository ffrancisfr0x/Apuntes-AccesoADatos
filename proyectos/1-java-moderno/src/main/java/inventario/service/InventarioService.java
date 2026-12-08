package inventario.service;

import inventario.model.Categoria;
import inventario.model.Producto;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/*
 * ==========================================================================
 *  SERVICE · las reglas y los cálculos (con STREAMS)
 * ==========================================================================
 *  Devuelve datos; NO imprime. El Main pregunta e imprime.
 *  Un método por "historia de usuario".
 *
 *  Patrón de un stream:   lista.stream()  ->  operaciones intermedias  ->  1 terminal
 *     filter(condición)   se queda con los que cumplen
 *     map(transformación) convierte cada elemento en otra cosa
 *     sorted(comparador)  ordena (sin tocar la lista original)
 *     toList() / count() / sum() / collect(...)   TERMINAL: produce el resultado
 * ==========================================================================
 */
public class InventarioService {

    private final List<Producto> productos;

    public InventarioService(List<Producto> productos) {
        this.productos = productos;
    }

    public List<Producto> listar() {
        return List.copyOf(productos);                         // copia de solo lectura
    }

    // filter: los que tienen stock 0
    public List<Producto> agotados() {
        return productos.stream()
                .filter(p -> p.stock() == 0)
                .toList();
    }

    // sorted + reversed: de más caro a más barato
    public List<Producto> porPrecioDesc() {
        return productos.stream()
                .sorted(Comparator.comparingDouble(Producto::precio).reversed())
                .toList();
    }

    // max devuelve Optional: puede no haber ninguno (lista vacía)
    public Optional<Producto> masCaro() {
        return productos.stream().max(Comparator.comparingDouble(Producto::precio));
    }

    // map a double + sum
    public double valorTotal() {
        return productos.stream().mapToDouble(Producto::valor).sum();
    }

    public double precioMedio() {
        return productos.stream().mapToDouble(Producto::precio).average().orElse(0);
    }

    // groupingBy + counting: cuántos por categoría (TreeMap = ordenado)
    public Map<Categoria, Long> contarPorCategoria() {
        return productos.stream()
                .collect(Collectors.groupingBy(Producto::categoria, TreeMap::new, Collectors.counting()));
    }

    // groupingBy + summingDouble: valor por categoría
    public Map<Categoria, Double> valorPorCategoria() {
        return productos.stream()
                .collect(Collectors.groupingBy(Producto::categoria, TreeMap::new,
                        Collectors.summingDouble(Producto::valor)));
    }

    // findFirst + Optional: buscar uno por nombre, sin distinguir mayúsculas
    public Optional<Producto> buscar(String nombre) {
        return productos.stream()
                .filter(p -> p.nombre().equalsIgnoreCase(nombre))
                .findFirst();
    }

    // map + joining: los nombres en una línea
    public String nombres() {
        return productos.stream().map(Producto::nombre).sorted().collect(Collectors.joining(", "));
    }

    // Regla de negocio: vender. Excepción si no se puede (el Main la captura)
    public Producto vender(String nombre, int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("las unidades tienen que ser mayores que 0");
        }
        Producto p = buscar(nombre).orElseThrow(() -> new IllegalStateException("No existe el producto " + nombre));
        if (p.stock() < unidades) {
            throw new IllegalStateException("Solo quedan " + p.stock() + " uds de " + p.nombre());
        }
        Producto actualizado = p.conStock(p.stock() - unidades);   // record: se crea uno nuevo
        productos.set(productos.indexOf(p), actualizado);           // y se sustituye en la lista
        return actualizado;
    }
}
