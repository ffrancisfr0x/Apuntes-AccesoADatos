package apuntes;

import apuntes.config.HibernateUtil;
import apuntes.model.Duenio;
import apuntes.model.Especie;
import apuntes.model.Mascota;
import apuntes.service.ClinicaService;
import apuntes.ui.Consola;
import org.hibernate.HibernateException;

import java.time.LocalDate;
import java.util.List;

/*
 * ==========================================================================
 *  CAPA PRESENTACIÓN · Main
 * ==========================================================================
 *  Igual que en JDBC: solo habla con el service. Las líneas "Hibernate: select ..."
 *  que salen por pantalla son el SQL que genera Hibernate (show_sql = true).
 *  HibernateException (unchecked) sustituye a la PersistenciaException de JDBC.
 * ==========================================================================
 */
public class Main {

    public static void main(String[] args) {
        ClinicaService service;
        try {
            service = ClinicaService.crear();
            System.out.println("Clínica conectada: " + service.verMascotas().size() + " mascotas");
        } catch (HibernateException e) {
            System.out.println(e.getMessage());
            return;
        }

        int opcion;
        do {
            System.out.println("""

                    === CLÍNICA VETERINARIA (Hibernate) ===
                    1. Ver mascotas                  6. Mascotas por especie
                    2. Buscar mascota por nombre     7. Ficha con vacunas
                    3. Alta de mascota               8. Vacunar
                    4. Actualizar peso               9. Dueño nuevo con su mascota
                    5. Dar de baja una mascota       0. Salir""");
            opcion = Consola.opcion();
            try {
                switch (opcion) {
                    case 1 -> imprimirConDuenio(service.verMascotas());
                    case 2 -> imprimir(service.buscar(Consola.texto("Nombre: ")));
                    case 3 -> alta(service);
                    case 4 -> {
                        int id = Consola.entero("Id de la mascota: ");
                        service.actualizarPeso(id, Consola.decimal("Peso nuevo (kg): "));
                        System.out.println("Peso actualizado");
                    }
                    case 5 -> {
                        int id = Consola.entero("Id de la mascota: ");
                        if (Consola.confirmar("¿Seguro?")) {
                            service.darDeBaja(id);
                            System.out.println("Mascota dada de baja");
                        }
                    }
                    case 6 -> service.mascotasPorEspecie().forEach((e, n) -> System.out.println(e + ": " + n));
                    case 7 -> {
                        Mascota m = service.ficha(Consola.entero("Id de la mascota: "));
                        System.out.println(m + " - dueño: " + m.getDuenio().getNombre()
                                + " - edad: " + m.getEdad() + " años - vacunas: " + m.getVacunas());
                    }
                    case 8 -> {
                        int id = Consola.entero("Id de la mascota: ");
                        System.out.println("Vacunas: " + service.vacunasDisponibles());
                        service.vacunar(id, Consola.texto("Vacuna: "));
                        System.out.println("Vacuna registrada");
                    }
                    case 9 -> altaDuenio(service);
                    case 0 -> System.out.println("Hasta luego");
                    default -> System.out.println("Opción no válida");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (HibernateException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);
        HibernateUtil.cerrar();
    }

    private static void alta(ClinicaService service) {
        String nombre = Consola.texto("Nombre: ");
        Especie especie = Consola.opcionEnum("Especie", Especie.class);
        LocalDate fecha = Consola.fechaOHoy("Fecha de nacimiento");
        double peso = Consola.decimal("Peso (kg): ");
        System.out.println("Dueños:");
        service.duenios().forEach(d -> System.out.println("  " + d));
        int duenioId = Consola.entero("Id del dueño: ");
        Mascota m = service.alta(nombre, especie, fecha, peso, duenioId);
        System.out.println("Mascota registrada con id " + m.getId());
    }

    private static void altaDuenio(ClinicaService service) {
        String nombreDuenio = Consola.texto("Nombre del dueño: ");
        String telefono = Consola.texto("Teléfono: ");
        String nombreMascota = Consola.texto("Nombre de la mascota: ");
        Especie especie = Consola.opcionEnum("Especie", Especie.class);
        LocalDate fecha = Consola.fechaOHoy("Fecha de nacimiento");
        double peso = Consola.decimal("Peso (kg): ");
        Duenio d = service.altaDuenioConMascota(nombreDuenio, telefono, nombreMascota, especie, fecha, peso);
        System.out.println("Dueño creado con id " + d.getId() + " y su mascota con id " + d.getMascotas().get(0).getId());
    }

    private static void imprimirConDuenio(List<Mascota> mascotas) {
        // getDuenio().getNombre() funciona fuera de la sesión porque la consulta hizo "join fetch"
        mascotas.forEach(m -> System.out.println(m + " - dueño: " + m.getDuenio().getNombre()));
    }

    private static void imprimir(List<Mascota> mascotas) {
        if (mascotas.isEmpty()) {
            System.out.println("No hay mascotas");
        } else {
            mascotas.forEach(System.out::println);
        }
    }
}
