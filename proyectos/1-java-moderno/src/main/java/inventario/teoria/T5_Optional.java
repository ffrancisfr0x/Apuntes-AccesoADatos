package inventario.teoria;

import inventario.data.DatosIniciales;
import inventario.model.Producto;

import java.util.List;
import java.util.Optional;

/*
 * ==========================================================================
 *  TEORÍA 5 · Optional: "puede que haya resultado, puede que no"
 * ==========================================================================
 *  Sustituye a devolver null (y a los NullPointerException).
 *  Lo devuelven findFirst, max, min... y tus DAO/repositorios (buscarPorId).
 *
 *   isPresent() / isEmpty()           ¿hay valor?
 *   orElse(valor)                     el valor o uno por defecto
 *   orElseThrow(() -> new Ex(...))    el valor o lanza excepción
 *   ifPresentOrElse(si, si no)        hacer una cosa u otra
 *   map(f)                            transformar el valor si existe
 *   Optional.ofNullable(x)            de algo que puede ser null (p. ej. session.find)
 * ==========================================================================
 */
public class T5_Optional {

    public static void main(String[] args) {
        List<Producto> ps = DatosIniciales.productos();

        Optional<Producto> monitor = buscar(ps, "monitor");
        Optional<Producto> silla = buscar(ps, "silla");

        System.out.println("¿Hay monitor? " + monitor.isPresent() + " · ¿hay silla? " + silla.isPresent());
        System.out.println("Precio del monitor: " + monitor.map(Producto::precio).orElse(0.0));
        System.out.println("Precio de la silla: " + silla.map(Producto::precio).orElse(0.0) + " (por defecto)");

        silla.ifPresentOrElse(
                p -> System.out.println("Encontrado: " + p),
                () -> System.out.println("No existe el producto silla"));

        try {
            silla.orElseThrow(() -> new IllegalStateException("No existe el producto silla"));
        } catch (IllegalStateException e) {
            System.out.println("orElseThrow -> " + e.getMessage());
        }

        Object deUnaBD = null;                         // como session.find(...) cuando no existe
        System.out.println("Optional.ofNullable(null).isEmpty() = " + Optional.ofNullable(deUnaBD).isEmpty());
    }

    static Optional<Producto> buscar(List<Producto> ps, String nombre) {
        return ps.stream().filter(p -> p.nombre().equalsIgnoreCase(nombre)).findFirst();
    }
}
