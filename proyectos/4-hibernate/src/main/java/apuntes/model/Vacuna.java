package apuntes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/*
 *  ENTIDAD Vacuna  ->  tabla vacuna      (lado INVERSO de la N-M)
 *  @ManyToMany(mappedBy = "vacunas"): la tabla intermedia la define Mascota.vacunas.
 *  Para añadir/quitar vacunas se modifica SIEMPRE el lado dueño (mascota.getVacunas()).
 */
@Entity
@Table(name = "vacuna")
public class Vacuna implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    @ManyToMany(mappedBy = "vacunas")
    private Set<Mascota> mascotas = new HashSet<>();

    public Vacuna() {
    }

    public Vacuna(String nombre) {
        this.nombre = nombre;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Set<Mascota> getMascotas() { return mascotas; }

    @Override
    public String toString() {
        return nombre;
    }
}
