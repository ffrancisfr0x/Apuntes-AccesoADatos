package inventario.data;

import inventario.model.Categoria;
import inventario.model.Producto;

import java.util.ArrayList;
import java.util.List;

/*  DATOS · los productos con los que arranca el programa (aquí no hay BD ni ficheros)  */
public class DatosIniciales {

    public static List<Producto> productos() {
        // new ArrayList<>(List.of(...)): List.of es INMUTABLE; la copiamos para poder añadir/quitar
        return new ArrayList<>(List.of(
                new Producto("Teclado", Categoria.PERIFERICOS, 25.0, 10),
                new Producto("Ratón", Categoria.PERIFERICOS, 12.5, 0),
                new Producto("Monitor", Categoria.PANTALLAS, 180.0, 4),
                new Producto("Portátil", Categoria.ORDENADORES, 799.0, 2),
                new Producto("Webcam", Categoria.PERIFERICOS, 45.0, 7),
                new Producto("Tablet", Categoria.ORDENADORES, 299.0, 0)));
    }
}
