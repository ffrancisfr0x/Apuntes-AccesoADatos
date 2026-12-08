package inventario.teoria;

import inventario.data.DatosIniciales;
import inventario.model.Categoria;
import inventario.model.Producto;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/*
 * ==========================================================================
 *  TEORÍA 3 · Streams: todas las operaciones que hay que saber
 * ==========================================================================
 *  lista.stream() -> [intermedias]* -> terminal
 *  - Las INTERMEDIAS devuelven otro stream y son perezosas (no hacen nada
 *    hasta que hay una terminal): filter, map, sorted, distinct, limit, skip
 *  - La TERMINAL produce el resultado y cierra el stream: toList, count,
 *    collect, forEach, min/max, findFirst, anyMatch, reduce...
 *  - Un stream NO modifica la lista original y solo se puede usar UNA vez.
 *
 *  "La historia de usuario dice..."     -> uso
 *   "solo los que..."                    filter
 *   "el nombre de..." / "convertir"      map
 *   "ordenados por..."                   sorted(Comparator...)
 *   "los N primeros"                     limit(n)
 *   "el de mayor/menor..."               max / min   (Optional)
 *   "¿hay alguno...?" / "¿todos...?"     anyMatch / allMatch / noneMatch
 *   "total" / "media"                    mapToDouble(...).sum() / .average()
 *   "por categoría"                      Collectors.groupingBy
 *   "separados por comas"                Collectors.joining(", ")
 * ==========================================================================
 */
public class T3_Streams {

    public static void main(String[] args) {
        List<Producto> ps = DatosIniciales.productos();

        // filter + map + toList
        List<String> agotados = ps.stream().filter(p -> p.stock() == 0).map(Producto::nombre).toList();
        System.out.println("1. Agotados: " + agotados);

        // sorted con Comparator (y reversed / thenComparing)
        List<String> porPrecio = ps.stream()
                .sorted(Comparator.comparingDouble(Producto::precio).reversed())
                .map(p -> p.nombre() + " " + p.precio()).toList();
        System.out.println("2. Por precio desc: " + porPrecio);
        List<String> porCatYNombre = ps.stream()
                .sorted(Comparator.comparing(Producto::categoria).thenComparing(Producto::nombre))
                .map(Producto::nombre).toList();
        System.out.println("3. Por categoría y luego nombre: " + porCatYNombre);

        // limit / skip
        System.out.println("4. Los 2 más baratos: " + ps.stream()
                .sorted(Comparator.comparingDouble(Producto::precio)).limit(2).map(Producto::nombre).toList());

        // count, sum, average, max
        System.out.println("5. ¿Cuántos con stock? " + ps.stream().filter(p -> p.stock() > 0).count());
        System.out.println("6. Unidades totales: " + ps.stream().mapToInt(Producto::stock).sum());
        System.out.println("7. Precio medio: " + ps.stream().mapToDouble(Producto::precio).average().orElse(0));
        System.out.println("8. Más caro: " + ps.stream().max(Comparator.comparingDouble(Producto::precio)).orElseThrow().nombre());

        // anyMatch / allMatch / noneMatch
        System.out.println("9. ¿Alguno > 500 €? " + ps.stream().anyMatch(p -> p.precio() > 500)
                + " · ¿todos con nombre? " + ps.stream().allMatch(p -> !p.nombre().isBlank())
                + " · ¿ninguno negativo? " + ps.stream().noneMatch(p -> p.precio() < 0));

        // distinct
        System.out.println("10. Categorías distintas: " + ps.stream().map(Producto::categoria).distinct().toList());

        // groupingBy: lista por clave, contar, media
        Map<Categoria, List<Producto>> porCategoria = ps.stream().collect(Collectors.groupingBy(Producto::categoria));
        System.out.println("11. Periféricos: " + porCategoria.get(Categoria.PERIFERICOS).stream().map(Producto::nombre).toList());
        System.out.println("12. Cuántos por categoría: " + ps.stream().collect(Collectors.groupingBy(Producto::categoria, Collectors.counting())));
        System.out.println("13. Precio medio por categoría: " + ps.stream().collect(Collectors.groupingBy(Producto::categoria, Collectors.averagingDouble(Producto::precio))));

        // partitioningBy: dos grupos (true / false)
        System.out.println("14. Con stock / sin stock: " + ps.stream()
                .collect(Collectors.partitioningBy(p -> p.stock() > 0, Collectors.counting())));

        // toMap y joining
        Map<String, Double> precios = ps.stream().collect(Collectors.toMap(Producto::nombre, Producto::precio));
        System.out.println("15. Precio del Monitor (toMap): " + precios.get("Monitor"));
        System.out.println("16. Nombres: " + ps.stream().map(Producto::nombre).collect(Collectors.joining(", ", "[", "]")));

        // reduce: combinar todos en uno
        double total = ps.stream().map(Producto::valor).reduce(0.0, Double::sum);
        System.out.println("17. Valor total con reduce: " + total);

        // Streams de números
        System.out.println("18. Cuadrados del 1 al 5: " + IntStream.rangeClosed(1, 5).map(n -> n * n).boxed().toList());
    }
}
