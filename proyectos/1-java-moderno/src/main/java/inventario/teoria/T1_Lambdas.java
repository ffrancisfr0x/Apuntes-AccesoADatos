package inventario.teoria;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/*
 * ==========================================================================
 *  TEORÍA 1 · Lambdas, interfaces funcionales y referencias a métodos
 * ==========================================================================
 *  Lambda = función sin nombre que se puede guardar en una variable o pasar
 *  como parámetro:   (parámetros) -> expresión      o   (p) -> { bloque; }
 *
 *  Interfaz funcional = interfaz con UN SOLO método abstracto
 *  (@FunctionalInterface). Las lambdas "rellenan" ese método.
 *
 *    Interfaz            método    recibe -> devuelve     ejemplo
 *    Predicate<T>        test      T -> boolean           s -> s.isEmpty()
 *    Function<T,R>       apply     T -> R                 s -> s.length()
 *    Consumer<T>         accept    T -> nada              s -> System.out.println(s)
 *    Supplier<T>         get       nada -> T              () -> LocalDate.now()
 *    BiFunction<T,U,R>   apply     T, U -> R              (a, b) -> a + b
 *
 *  Referencia a método (atajo de una lambda que solo llama a un método):
 *    String::length        = s -> s.length()
 *    System.out::println   = x -> System.out.println(x)
 *    ArrayList::new        = () -> new ArrayList<>()
 *
 *  Las variables de fuera que usa una lambda deben ser "effectively final"
 *  (no se reasignan después).
 * ==========================================================================
 */
public class T1_Lambdas {

    public static void main(String[] args) {
        Predicate<String> vacio = s -> s.isEmpty();
        Function<String, Integer> longitud = String::length;            // referencia a método
        Consumer<String> imprimir = System.out::println;
        Supplier<LocalDate> hoy = LocalDate::now;
        BiFunction<Integer, Integer, Integer> suma = (a, b) -> a + b;

        System.out.println("¿\"\" está vacío? " + vacio.test(""));
        System.out.println("Longitud de \"Hibernate\": " + longitud.apply("Hibernate"));
        imprimir.accept("Esto lo imprime un Consumer");
        System.out.println("Hoy es " + hoy.get());
        System.out.println("2 + 3 = " + suma.apply(2, 3));

        // Combinar predicados
        Predicate<String> largo = s -> s.length() > 5;
        Predicate<String> largoYConA = largo.and(s -> s.contains("a"));
        System.out.println("\"Hibernate\" largo y con 'a': " + largoYConA.test("Hibernate"));

        // Pasar una lambda como parámetro: el método no sabe QUÉ filtro es
        List<String> palabras = List.of("JDBC", "Hibernate", "", "JSON", "Maven");
        System.out.println("Sin vacías: " + filtrar(palabras, vacio.negate()));
        System.out.println("Largas: " + filtrar(palabras, largo));

        // Supplier con constructor
        Supplier<List<String>> nuevaLista = ArrayList::new;
        List<String> l = nuevaLista.get();
        l.add("creada con ArrayList::new");
        System.out.println(l);

        int minimo = 4;                         // effectively final: no se reasigna
        System.out.println("Más de 4 letras: " + filtrar(palabras, s -> s.length() > minimo));
    }

    static List<String> filtrar(List<String> lista, Predicate<String> condicion) {
        List<String> resultado = new ArrayList<>();
        for (String s : lista) {
            if (condicion.test(s)) {
                resultado.add(s);
            }
        }
        return resultado;
    }
}
