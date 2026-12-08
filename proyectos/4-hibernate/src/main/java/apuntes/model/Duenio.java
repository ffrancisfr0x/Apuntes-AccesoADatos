package apuntes.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/*
 * ==========================================================================
 *  ENTIDAD Duenio  ->  tabla dueno      (lado "1" de la relación 1-N)
 * ==========================================================================
 *  @Entity     esta clase se guarda en la BD (obligatorio)
 *  @Table      nombre de la tabla (si no se pone: el de la clase)
 *  @Id         clave primaria (obligatoria; Integer o Long)
 *  @GeneratedValue(strategy = IDENTITY)  la genera la BD (AUTO_INCREMENT)
 *  @Column     solo hace falta si el nombre o las restricciones cambian
 *
 *  Requisitos de una entidad: constructor VACÍO, getters/setters, Serializable
 *  (lo pide el temario). Con Lombok: @Data @NoArgsConstructor + @ToString.Exclude
 *  en las listas.
 *
 *  RELACIÓN 1-N (lado "contenedor"):
 *   @OneToMany(mappedBy = "duenio")  -> "duenio" es el ATRIBUTO de Mascota que
 *                                      tiene la clave foránea (el lado dueño)
 *   cascade = ALL        lo que le pase al dueño (persist, remove...) le pasa a sus mascotas
 *   orphanRemoval = true si quito una mascota de la lista, se BORRA de la BD
 *   La lista se inicializa vacía. Por defecto es LAZY: no se carga hasta usarla.
 * ==========================================================================
 */
@Entity
@Table(name = "dueno")
public class Duenio implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 9)
    private String telefono;

    @OneToMany(mappedBy = "duenio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Mascota> mascotas = new ArrayList<>();

    public Duenio() {
    }

    public Duenio(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    // Métodos de mantenimiento: actualizan LOS DOS lados de la relación a la vez
    public void addMascota(Mascota m) {
        mascotas.add(m);
        m.setDuenio(this);
    }

    public void removeMascota(Mascota m) {
        mascotas.remove(m);
        m.setDuenio(null);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public List<Mascota> getMascotas() { return mascotas; }
    public void setMascotas(List<Mascota> mascotas) { this.mascotas = mascotas; }

    // SIN la lista de mascotas: si no, Mascota.toString -> Duenio.toString -> ... StackOverflowError
    @Override
    public String toString() {
        return id + ". " + nombre + " (" + telefono + ")";
    }
}
