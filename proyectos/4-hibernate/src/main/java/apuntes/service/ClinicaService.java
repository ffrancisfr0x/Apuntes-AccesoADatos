package apuntes.service;

import apuntes.config.HibernateUtil;
import apuntes.model.Duenio;
import apuntes.model.Especie;
import apuntes.model.Mascota;
import apuntes.model.Vacuna;
import apuntes.repository.DuenioRepository;
import apuntes.repository.MascotaRepository;
import apuntes.repository.VacunaRepository;
import apuntes.repository.hibernate.DuenioRepositoryHibernate;
import apuntes.repository.hibernate.MascotaRepositoryHibernate;
import apuntes.repository.hibernate.VacunaRepositoryHibernate;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/*
 * ==========================================================================
 *  CAPA SERVICE · reglas de la clínica
 * ==========================================================================
 *  Compara con el ClinicaService de JDBC: es CASI IGUAL. Solo cambia de qué
 *  clases son los repositorios en crear(). Esa es la gracia de las capas.
 *  Aquí no hay HQL ni println.
 *    IllegalArgumentException -> un dato no vale
 *    IllegalStateException    -> algo no existe / regla que no se cumple
 * ==========================================================================
 */
public class ClinicaService {

    private final MascotaRepository mascotas;
    private final DuenioRepository duenios;
    private final VacunaRepository vacunas;

    public static ClinicaService crear() {
        SessionFactory sf = HibernateUtil.getSessionFactory();
        return new ClinicaService(new MascotaRepositoryHibernate(sf), new DuenioRepositoryHibernate(sf),
                new VacunaRepositoryHibernate(sf));
    }

    public ClinicaService(MascotaRepository mascotas, DuenioRepository duenios, VacunaRepository vacunas) {
        this.mascotas = mascotas;
        this.duenios = duenios;
        this.vacunas = vacunas;
    }

    // HU-01
    public List<Mascota> verMascotas() {
        return mascotas.listarConDuenio();
    }

    // HU-02
    public List<Mascota> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("escribe algo para buscar");
        }
        return mascotas.buscarPorNombre(texto.trim());
    }

    public List<Duenio> duenios() {
        return duenios.listarTodos();
    }

    public List<Vacuna> vacunasDisponibles() {
        return vacunas.listarTodas();
    }

    // HU-03
    public Mascota alta(String nombre, Especie especie, LocalDate fechaNacimiento, double peso, int duenioId) {
        List<String> errores = validarMascota(nombre, fechaNacimiento, peso);
        if (duenios.buscarPorId(duenioId).isEmpty()) {
            errores.add("no existe el dueño " + duenioId);
        }
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }
        return mascotas.guardar(new Mascota(nombre.trim(), especie, fechaNacimiento, peso), duenioId);
    }

    // HU-04
    public void actualizarPeso(int id, double peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException("el peso tiene que ser mayor que 0");
        }
        if (!mascotas.actualizarPeso(id, peso)) {
            throw new IllegalStateException("No existe la mascota " + id);
        }
    }

    // HU-05
    public void darDeBaja(int id) {
        if (!mascotas.eliminar(id)) {
            throw new IllegalStateException("No existe la mascota " + id);
        }
    }

    // HU-06
    public Map<String, Long> mascotasPorEspecie() {
        return mascotas.contarPorEspecie();
    }

    // HU-07: ficha con vacunas
    public Mascota ficha(int id) {
        return mascotas.buscarConVacunas(id)
                .orElseThrow(() -> new IllegalStateException("No existe la mascota " + id));
    }

    // HU-08: vacunar (N-M)
    public void vacunar(int mascotaId, String nombreVacuna) {
        Mascota m = ficha(mascotaId);
        Vacuna v = vacunas.buscarPorNombre(nombreVacuna == null ? "" : nombreVacuna.trim())
                .orElseThrow(() -> new IllegalStateException("No existe la vacuna " + nombreVacuna));
        boolean yaVacunada = m.getVacunas().stream().anyMatch(x -> x.getId().equals(v.getId()));
        if (yaVacunada) {
            throw new IllegalStateException(m.getNombre() + " ya tiene la vacuna " + v.getNombre());
        }
        mascotas.vacunar(mascotaId, v.getId());
    }

    // HU-09: dueño nuevo con su primera mascota (cascade)
    public Duenio altaDuenioConMascota(String nombreDuenio, String telefono,
                                      String nombreMascota, Especie especie, LocalDate fecha, double peso) {
        List<String> errores = validarMascota(nombreMascota, fecha, peso);
        if (nombreDuenio == null || nombreDuenio.isBlank()) {
            errores.add("el nombre del dueño es obligatorio");
        }
        if (telefono == null || !telefono.matches("\\d{9}")) {
            errores.add("el teléfono tiene que tener 9 dígitos");
        } else if (duenios.buscarPorTelefono(telefono).isPresent()) {
            errores.add("ya hay un dueño con el teléfono " + telefono);
        }
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }
        Duenio d = new Duenio(nombreDuenio.trim(), telefono);
        d.addMascota(new Mascota(nombreMascota.trim(), especie, fecha, peso));   // los dos lados
        return duenios.guardarConMascotas(d);
    }

    private List<String> validarMascota(String nombre, LocalDate fecha, double peso) {
        List<String> errores = new ArrayList<>();
        if (nombre == null || nombre.isBlank()) {
            errores.add("el nombre es obligatorio");
        }
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            errores.add("la fecha de nacimiento no puede ser futura");
        }
        if (peso <= 0) {
            errores.add("el peso tiene que ser mayor que 0");
        }
        return errores;
    }
}
