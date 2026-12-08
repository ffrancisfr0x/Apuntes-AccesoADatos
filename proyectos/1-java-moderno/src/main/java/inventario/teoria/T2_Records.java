package inventario.teoria;

import inventario.model.Categoria;
import inventario.model.Producto;

/*
 * ==========================================================================
 *  TEORÍA 2 · Records
 * ==========================================================================
 *  record Producto(String nombre, ...)  genera: constructor, accesores
 *  nombre() (SIN get), equals, hashCode, toString. Es final e inmutable.
 *
 *  Clase normal vs record:
 *   - clase: atributos privados + constructor + getX/setX + equals/hashCode/toString a mano
 *            (o con Lombok @Data)
 *   - record: una línea; sin setters
 *  Cuándo record: datos que no cambian (DTO, filas de un CSV, resultados).
 *  Cuándo clase: entidades de Hibernate/JPA (necesitan constructor vacío y setters).
 * ==========================================================================
 */
public class T2_Records {

    public static void main(String[] args) {
        Producto a = new Producto("Teclado", Categoria.PERIFERICOS, 25.0, 10);
        Producto b = new Producto("Teclado", Categoria.PERIFERICOS, 25.0, 10);

        System.out.println("toString automático: " + a);
        System.out.println("Accesor sin get: a.nombre() = " + a.nombre());
        System.out.println("equals automático (mismos datos): " + a.equals(b) + "   ¿mismo objeto? " + (a == b));
        System.out.println("Método propio valor(): " + a.valor());

        // Inmutable: para cambiar, se crea otro
        Producto c = a.conStock(3);
        System.out.println("conStock(3) crea otro: " + c + "  (a sigue con " + a.stock() + ")");

        // Constructor compacto validando
        try {
            new Producto("", Categoria.PANTALLAS, -5, 1);
        } catch (IllegalArgumentException e) {
            System.out.println("Validación del constructor compacto: " + e.getMessage());
        }
    }
}
