package apuntes.model;

import java.time.LocalDate;
import java.util.Objects;

/*
 *  CAPA MODELO · Entidad Contacto  ->  tabla contacto
 *
 *   columna        atributo         tipo Java
 *   id             id               Integer   (null hasta que se inserta)
 *   nombre         nombre           String
 *   email          email            String
 *   fecha_alta     fechaAlta        LocalDate (SQL DATE <-> java.sql.Date <-> LocalDate)
 *   grupo_id       grupoId          Integer   (null = sin grupo; por eso no int)
 *
 *  nombreGrupo NO es una columna de contacto: se rellena al leer con un JOIN
 *  para poder mostrar "Ana López (Clase)" sin otra consulta.
 */
public class Contacto {

    private Integer id;
    private String nombre;
    private String email;
    private LocalDate fechaAlta;
    private Integer grupoId;
    private String nombreGrupo;     // solo lectura (viene del JOIN)

    public Contacto() {
    }

    // Para crear uno nuevo (sin id)
    public Contacto(String nombre, String email, LocalDate fechaAlta, Integer grupoId) {
        this(null, nombre, email, fechaAlta, grupoId);
    }

    public Contacto(Integer id, String nombre, String email, LocalDate fechaAlta, Integer grupoId) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.fechaAlta = fechaAlta;
        this.grupoId = grupoId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(LocalDate fechaAlta) { this.fechaAlta = fechaAlta; }

    public Integer getGrupoId() { return grupoId; }
    public void setGrupoId(Integer grupoId) { this.grupoId = grupoId; }

    public String getNombreGrupo() { return nombreGrupo; }
    public void setNombreGrupo(String nombreGrupo) { this.nombreGrupo = nombreGrupo; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Contacto c)) return false;
        return Objects.equals(id, c.id) && Objects.equals(nombre, c.nombre) && Objects.equals(email, c.email)
                && Objects.equals(fechaAlta, c.fechaAlta) && Objects.equals(grupoId, c.grupoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, email, fechaAlta, grupoId);
    }

    @Override
    public String toString() {
        return "Contacto{id=" + id + ", nombre='" + nombre + "', email='" + email + "', fechaAlta=" + fechaAlta
                + ", grupoId=" + grupoId + ", nombreGrupo='" + nombreGrupo + "'}";
    }
}
