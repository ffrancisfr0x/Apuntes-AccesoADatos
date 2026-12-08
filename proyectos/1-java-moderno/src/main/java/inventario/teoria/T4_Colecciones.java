package inventario.teoria;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/*
 * ==========================================================================
 *  TEORÍA 4 · Colecciones: List, Set, Map
 * ==========================================================================
 *   List  ordenada por posición, ADMITE duplicados
 *         ArrayList (acceso por índice rápido) · LinkedList (insertar/quitar en extremos)
 *   Set   SIN duplicados
 *         HashSet (sin orden) · LinkedHashSet (orden de inserción) · TreeSet (ordenado)
 *   Map   pares clave -> valor, claves únicas
 *         HashMap (sin orden) · LinkedHashMap (inserción) · TreeMap (ordenado por clave)
 *
 *  Objetos propios en HashSet o como clave de HashMap: necesitan equals y
 *  hashCode (los records y Lombok @Data ya los traen).
 *
 *  Borrar mientras recorres: con Iterator.remove() o removeIf.
 *  Con lista.remove() dentro de un for-each -> ConcurrentModificationException.
 *
 *  List.of / Set.of / Map.of crean colecciones INMUTABLES (add -> excepción).
 * ==========================================================================
 */
public class T4_Colecciones {

    public static void main(String[] args) {
        // ---------------- List ----------------
        List<String> lista = new ArrayList<>(List.of("Teclado", "Ratón", "Monitor", "Ratón"));
        lista.add("Webcam");
        lista.set(0, "Teclado mecánico");
        System.out.println("List: " + lista + " · get(1)=" + lista.get(1) + " · indexOf(Ratón)=" + lista.indexOf("Ratón"));
        lista.sort(String::compareTo);
        System.out.println("Ordenada: " + lista);

        // ---------------- Set ----------------
        List<String> categorias = List.of("PANTALLAS", "PERIFERICOS", "PANTALLAS", "ORDENADORES");
        System.out.println("\nHashSet (sin orden): " + new HashSet<>(categorias));
        System.out.println("LinkedHashSet (orden de inserción): " + new LinkedHashSet<>(categorias));
        System.out.println("TreeSet (ordenado): " + new TreeSet<>(categorias));
        Set<String> a = new TreeSet<>(Set.of("JDBC", "JSON", "CSV"));
        Set<String> b = new TreeSet<>(Set.of("JSON", "XML"));
        Set<String> union = new TreeSet<>(a); union.addAll(b);
        Set<String> interseccion = new TreeSet<>(a); interseccion.retainAll(b);
        Set<String> diferencia = new TreeSet<>(a); diferencia.removeAll(b);
        System.out.println("Unión " + union + " · intersección " + interseccion + " · diferencia " + diferencia);

        // ---------------- Map ----------------
        Map<String, Integer> stock = new HashMap<>();
        stock.put("Teclado", 10);
        stock.put("Ratón", 0);
        stock.merge("Teclado", 5, Integer::sum);          // si existe, suma; si no, pone 5
        stock.merge("Monitor", 4, Integer::sum);
        stock.putIfAbsent("Ratón", 99);                   // ya existe: no cambia
        System.out.println("\nMap: " + new TreeMap<>(stock));
        System.out.println("getOrDefault(Tablet, 0) = " + stock.getOrDefault("Tablet", 0)
                + " · containsKey(Ratón) = " + stock.containsKey("Ratón"));
        for (Map.Entry<String, Integer> e : new TreeMap<>(stock).entrySet()) {
            System.out.println("  " + e.getKey() + " -> " + e.getValue());
        }

        // ---------------- Borrar mientras se recorre ----------------
        List<String> productos = new ArrayList<>(List.of("Teclado", "Ratón", "Tablet", "Monitor"));
        try {
            for (String p : productos) {
                if (p.startsWith("T")) productos.remove(p);        // MAL
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("\nfor-each + remove -> ConcurrentModificationException");
        }
        productos = new ArrayList<>(List.of("Teclado", "Ratón", "Tablet", "Monitor"));
        Iterator<String> it = productos.iterator();
        while (it.hasNext()) {
            if (it.next().startsWith("T")) it.remove();            // BIEN
        }
        System.out.println("Con Iterator.remove(): " + productos);
        List<String> otra = new ArrayList<>(List.of("Teclado", "Ratón", "Tablet", "Monitor"));
        otra.removeIf(p -> p.startsWith("T"));                     // BIEN y más corto
        System.out.println("Con removeIf: " + otra);

        // ---------------- Inmutables ----------------
        try {
            List.of("a", "b").add("c");
        } catch (UnsupportedOperationException e) {
            System.out.println("List.of es inmutable -> UnsupportedOperationException");
        }
    }
}
