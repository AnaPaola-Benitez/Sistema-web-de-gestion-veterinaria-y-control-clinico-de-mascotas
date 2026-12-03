package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioCita;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Modelo.Mascota;

/** Cancelación de citas sin eliminar el registro ni sus datos. */
@ExtendWith(MockitoExtension.class)
class ServicioCitaCancelacionTest {

    private static final int ID_CITA = 25;
    private static final LocalDate FECHA = LocalDate.of(2026, 12, 14);
    private static final LocalTime HORA = LocalTime.of(10, 30);

    @Mock
    private RepositorioCita repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioCita servicio;

    private Cita cita;
    private Mascota mascota;

    @BeforeEach
    void prepararDatos() {
        mascota = new Mascota();
        mascota.setId(7);
        mascota.setNombre("Canela");

        cita = new Cita();
        cita.setId(ID_CITA);
        cita.setMascota(mascota);
        cita.setFecha(FECHA);
        cita.setHora(HORA);
        cita.setMotivo("Consulta general");
        cita.setEstado(EstadoCita.PROGRAMADA);
    }

    @Test
    void cancelar_citaExistente_cambiaEstadoYConservaDatosSinEliminar() {
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.of(cita));

        servicio.cancelar(ID_CITA);

        assertAll(
                () -> assertEquals(EstadoCita.CANCELADA, cita.getEstado()),
                () -> assertEquals(ID_CITA, cita.getId()),
                () -> assertSame(mascota, cita.getMascota()),
                () -> assertEquals(FECHA, cita.getFecha()),
                () -> assertEquals(HORA, cita.getHora()),
                () -> assertEquals("Consulta general", cita.getMotivo()));
        verify(repositorio).findById(ID_CITA);
        verify(repositorio).save(cita);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void cancelar_dosSolicitudes_mantieneEstadoCancelada() {
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.of(cita));

        servicio.cancelar(ID_CITA);
        servicio.cancelar(ID_CITA);

        assertEquals(EstadoCita.CANCELADA, cita.getEstado());
        verify(repositorio, times(2)).findById(ID_CITA);
        verify(repositorio, times(2)).save(cita);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void cancelar_citaInexistente_rechazaSinEscribir() {
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.cancelar(ID_CITA));

        assertEquals("Id de cita inexistente", error.getMessage());
        verify(repositorio).findById(ID_CITA);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }
}
