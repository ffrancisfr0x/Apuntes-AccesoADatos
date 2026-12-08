package inventario.model;

/*
 * ==========================================================================
 *  MODELO · record Producto
 * ==========================================================================
 *  Un record es una clase INMUTABLE de datos. Java genera solo:
 *   - constructor con todos los campos
 *   - getters SIN "get":  p.nombre(), p.precio()
 *   - equals, hashCode y toString
 *  No tiene setters: para "cambiar" un producto se crea otro (ver conStock).
 *
 *  Constructor COMPACTO: se ejecuta en cada new Producto(...). Sirve para
 *  VALIDAR: si un dato está mal, lanza IllegalArgumentException y el objeto
 *  no llega a existir.
 *
 *  Ojo: un record NO puede ser entidad de Hibernate (no tiene constructor
 *  vacío ni setters). Sí vale para ficheros (CSV/JSON) y como DTO.
 * ==========================================================================
 */
public record Producto(String nombre, Categoria categoria, double precio, int stock) {

    public Producto {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("el nombre es obligatorio");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("la categoría es obligatoria");
        }
        if (precio < 0) {
            throw new IllegalArgumentException("el precio no puede ser negativo");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("el stock no puede ser negativo");
        }
    }

    // Un record puede tener métodos propios
    public double valor() {
        return precio * stock;
    }

    // "Modificar" un record = crear uno nuevo con el dato cambiado
    public Producto conStock(int nuevoStock) {
        return new Producto(nombre, categoria, precio, nuevoStock);
    }
}
