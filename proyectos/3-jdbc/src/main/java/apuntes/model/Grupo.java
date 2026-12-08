package apuntes.model;

import java.util.Objects;

/*
 *  CAPA MODELO · Entidad Grupo  ->  tabla grupo
 *
 *  ENTIDAD: clase que representa un concepto con identidad propia.
 *    clase Grupo  <-> tabla grupo
 *    atributo     <-> columna
 *    objeto       <-> fila
 *  Es un POJO: sin dependencias de JDBC ni de ningún framework.
 *  Con Lombok sería: @Data @NoArgsConstructor @AllArgsConstructor
 *
 *  id es Integer (no int) para poder valer null = "todavía no está en la BD".
 */
public class Grupo {

    private Integer id;
    private String nombre;

    public Grupo() {
    }

    public Grupo(String nombre) {
        this.nombre = nombre;
    }

    public Grupo(Integer id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Grupo g && Objects.equals(id, g.id) && Objects.equals(nombre, g.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre);
    }

    @Override
    public String toString() {
        return "Grupo{id=" + id + ", nombre='" + nombre + "'}";
    }
}
