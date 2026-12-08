package apuntes.service;

import apuntes.model.Duenio;
import apuntes.model.Especie;
import apuntes.model.Mascota;
import apuntes.model.Vacuna;
import apuntes.repository.DuenioRepository;
import apuntes.repository.MascotaRepository;
import apuntes.repository.VacunaRepository;
import org.hibernate.HibernateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/*
 * ==========================================================================
 *  TESTS DEL SERVICE CON MOCKITO  (botón verde de la clase, o: mvn test)
 * ==========================================================================
 *  Se prueba SOLO el service (sus reglas), sin base de datos: los repositorios
 *  son MOCKS (objetos falsos que hacen lo que les digamos).
 *
 *   mock(Clase.class)                       crea el objeto falso
 *   when(mock.metodo(args)).thenReturn(x)   "cuando te llamen así, devuelve x"
 *   when(...).thenThrow(new Excepcion())    "...lanza esta excepción"
 *   verify(mock).metodo(args)               comprobar que SE LLAMÓ
 *   verify(mock, never()).metodo(any())     comprobar que NO se llamó
 *   any(), anyInt(), eq(valor)              "cualquier valor" / "este valor"
 *
 *  Estructura de cada test:  preparar (when) -> ejecutar -> comprobar (assert/verify)
 * ==========================================================================
 */
class ClinicaServiceTest {

    private MascotaRepository mascotas;
    private DuenioRepository duenios;
    private VacunaRepository vacunas;
    private ClinicaService service;

    @BeforeEach
    void setUp() {
        mascotas = mock(MascotaRepository.class);
        duenios = mock(DuenioRepository.class);
        vacunas = mock(VacunaRepository.class);
        service = new ClinicaService(mascotas, duenios, vacunas);
    }

    @Test
    @DisplayName("alta: datos correctos -> se guarda la mascota con su dueño")
    void alta_datosCorrectos_guarda() {
        when(duenios.buscarPorId(1)).thenReturn(Optional.of(new Duenio("Laura", "600111222")));
        when(mascotas.guardar(any(Mascota.class), eq(1))).thenAnswer(inv -> inv.getArgument(0));

        Mascota m = service.alta("Kira", Especie.PERRO, LocalDate.of(2024, 6, 1), 8.4, 1);

        assertEquals("Kira", m.getNombre());
        verify(mascotas).guardar(any(Mascota.class), eq(1));
    }

    @Test
    @DisplayName("alta: peso negativo y dueño que no existe -> error con los dos motivos y NO se guarda")
    void alta_datosMal_lanzaYNoGuarda() {
        when(duenios.buscarPorId(9)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.alta("Kira", Especie.PERRO, LocalDate.of(2024, 6, 1), -1, 9));

        assertTrue(e.getMessage().contains("peso"));
        assertTrue(e.getMessage().contains("no existe el dueño 9"));
        verify(mascotas, never()).guardar(any(), anyInt());
    }

    @Test
    @DisplayName("actualizarPeso: la mascota no existe -> IllegalStateException")
    void actualizarPeso_noExiste_lanza() {
        when(mascotas.actualizarPeso(99, 5.0)).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> service.actualizarPeso(99, 5.0));
    }

    @Test
    @DisplayName("actualizarPeso: peso 0 -> no llega ni a llamar al repositorio")
    void actualizarPeso_pesoCero_noLlamaAlRepositorio() {
        assertThrows(IllegalArgumentException.class, () -> service.actualizarPeso(1, 0));
        verifyNoInteractions(mascotas);
    }

    @Test
    @DisplayName("darDeBaja: si la BD falla, la excepción llega hasta arriba")
    void darDeBaja_errorDeBaseDeDatos_sePropaga() {
        when(mascotas.eliminar(1)).thenThrow(new HibernateException("BD caída"));

        assertThrows(HibernateException.class, () -> service.darDeBaja(1));
    }

    @Test
    @DisplayName("vacunar: ya tiene esa vacuna -> error y no se vacuna otra vez")
    void vacunar_yaVacunada_lanza() {
        Vacuna rabia = new Vacuna("Rabia");
        rabia.setId(1);
        Mascota toby = new Mascota("Toby", Especie.PERRO, LocalDate.of(2019, 3, 10), 12.5);
        toby.getVacunas().add(rabia);
        when(mascotas.buscarConVacunas(1)).thenReturn(Optional.of(toby));
        when(vacunas.buscarPorNombre("Rabia")).thenReturn(Optional.of(rabia));

        assertThrows(IllegalStateException.class, () -> service.vacunar(1, "Rabia"));
        verify(mascotas, never()).vacunar(anyInt(), anyInt());
    }
}
