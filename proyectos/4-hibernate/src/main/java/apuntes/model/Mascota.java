package apuntes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.hibernate.annotations.Formula;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/*
 * ==========================================================================
 *  ENTIDAD Mascota  ->  tabla mascota     (lado "N": tiene la clave foránea)
 * ==========================================================================
 *  @Enumerated(STRING)   guarda el enum como texto ("PERRO")
 *  @Column(name = ...)   el atributo es fechaNacimiento, la columna fecha_nacimiento
 *  LocalDate             se mapea solo a DATE. (@Temporal solo hacía falta con el
 *                        antiguo java.util.Date: con java.time NO se usa)
 *
 *  RELACIÓN N-1 (lado "dueño" de la relación: el que tiene la FK):
 *   @ManyToOne(fetch = LAZY)          por defecto sería EAGER; LAZY = cargar solo si se usa
 *   @JoinColumn(name = "dueno_id")    nombre de la columna de la clave foránea
 *
 *  RELACIÓN N-M con Vacuna (tabla intermedia mascota_vacuna):
 *   @ManyToMany + @JoinTable  -> Mascota es el lado dueño (el que define la tabla)
 *   Set y no List: con Set Hibernate gestiona mejor la tabla intermedia
 *
 *  @Formula   campo CALCULADO por SQL al cargar (no es una columna; solo lectura)
 *  @Transient atributo que NO se guarda en la BD (solo vive en memoria)
 * ==========================================================================
 */
@Entity
@Table(name = "mascota")
public class Mascota implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Especie especie;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false)
    private double peso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dueno_id", nullable = false)
    private Duenio duenio;

    @ManyToMany
    @JoinTable(name = "mascota_vacuna",
            joinColumns = @JoinColumn(name = "mascota_id"),
            inverseJoinColumns = @JoinColumn(name = "vacuna_id"))
    private Set<Vacuna> vacunas = new HashSet<>();

    // Edad aproximada en años, calculada por MySQL cada vez que se carga la mascota
    @Formula("YEAR(CURDATE()) - YEAR(fecha_nacimiento)")
    private Integer edad;

    // Solo en memoria: Hibernate lo ignora (no hay columna)
    @Transient
    private String notaTemporal;

    public Mascota() {
    }

    public Mascota(String nombre, Especie especie, LocalDate fechaNacimiento, double peso) {
        this.nombre = nombre;
        this.especie = especie;
        this.fechaNacimiento = fechaNacimiento;
        this.peso = peso;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Especie getEspecie() { return especie; }
    public void setEspecie(Especie especie) { this.especie = especie; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }
    public Duenio getDuenio() { return duenio; }
    public void setDuenio(Duenio duenio) { this.duenio = duenio; }
    public Set<Vacuna> getVacunas() { return vacunas; }
    public void setVacunas(Set<Vacuna> vacunas) { this.vacunas = vacunas; }
    public Integer getEdad() { return edad; }
    public String getNotaTemporal() { return notaTemporal; }
    public void setNotaTemporal(String notaTemporal) { this.notaTemporal = notaTemporal; }

    // SIN duenio ni vacunas: evita referencias circulares y LazyInitializationException
    @Override
    public String toString() {
        return id + ". " + nombre + " (" + especie + ", " + String.format(Locale.ROOT, "%.2f", peso) + " kg)";
    }
}
