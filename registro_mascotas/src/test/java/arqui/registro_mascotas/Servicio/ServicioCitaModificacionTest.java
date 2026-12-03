package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.sql.SQLException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioCita;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Modelo.Mascota;

/** Modificación sin colisionar con otras citas ni perder la identidad. */
@ExtendWith(MockitoExtension.class)
class ServicioCitaModificacionTest {

    private static final int ID_CITA = 25;
    private static final LocalDate FECHA_ORIGINAL = LocalDate.of(2026, 12, 14);
    private static final LocalTime HORA_ORIGINAL = LocalTime.of(9, 0);

    @Mock
    private RepositorioCita repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioCita servicio;

    private Cita existente;
    private Cita cambios;
    private Mascota mascotaOriginal;
    private Mascota mascotaPersistida;

    @BeforeEach
    void prepararDatos() {
        mascotaOriginal = new Mascota();
        mascotaOriginal.setId(3);
        mascotaOriginal.setNombre("Luna");

        existente = new Cita();
        existente.setId(ID_CITA);
        existente.setMascota(mascotaOriginal);
        existente.setFecha(FECHA_ORIGINAL);
        existente.setHora(HORA_ORIGINAL);
        existente.setMotivo("Control anterior");
        existente.setEstado(EstadoCita.PROGRAMADA);

        Mascota mascotaRecibida = new Mascota();
        mascotaRecibida.setId(7);
        mascotaRecibida.setNombre("Nombre recibido");

        mascotaPersistida = new Mascota();
        mascotaPersistida.setId(7);
        mascotaPersistida.setNombre("Canela");

        cambios = new Cita();
        cambios.setId(999);
        cambios.setMascota(mascotaRecibida);
        cambios.setFecha(LocalDate.of(2026, 12, 16));
        cambios.setHora(LocalTime.of(11, 30));
        cambios.setMotivo("  Revisión general  ");
        cambios.setEstado(null);
    }

    @Test
    void modificar_datosValidos_conservaIdYEstadoYUsaMascotaPersistida() {
        prepararModificacionDisponible();

        Cita resultado = servicio.modificar(ID_CITA, cambios);

        assertAll(
                () -> assertSame(existente, resultado),
                () -> assertEquals(ID_CITA, resultado.getId()),
                () -> assertSame(mascotaPersistida, resultado.getMascota()),
                () -> assertEquals(cambios.getFecha(), resultado.getFecha()),
                () -> assertEquals(cambios.getHora(), resultado.getHora()),
                () -> assertEquals("Revisión general", resultado.getMotivo()),
                () -> assertEquals(EstadoCita.PROGRAMADA, resultado.getEstado()));
        verify(repositorio).existsByFechaAndHoraAndEstadoNotAndIdNot(
                cambios.getFecha(), cambios.getHora(), EstadoCita.CANCELADA, ID_CITA);
        verify(repositorio).saveAndFlush(existente);
    }

    @Test
    void modificar_mismoHorario_excluyeLaPropiaCitaYPermiteGuardar() {
        cambios.setFecha(FECHA_ORIGINAL);
        cambios.setHora(HORA_ORIGINAL);
        prepararModificacionDisponible();

        Cita resultado = servicio.modificar(ID_CITA, cambios);

        assertEquals(FECHA_ORIGINAL, resultado.getFecha());
        assertEquals(HORA_ORIGINAL, resultado.getHora());
        verify(repositorio).existsByFechaAndHoraAndEstadoNotAndIdNot(
                FECHA_ORIGINAL, HORA_ORIGINAL, EstadoCita.CANCELADA, ID_CITA);
        verify(repositorio).saveAndFlush(existente);
    }

    @Test
    void modificar_estadoInformado_actualizaEstado() {
        cambios.setEstado(EstadoCita.ATENDIDA);
        prepararModificacionDisponible();

        Cita resultado = servicio.modificar(ID_CITA, cambios);

        assertEquals(EstadoCita.ATENDIDA, resultado.getEstado());
        verify(repositorio).saveAndFlush(existente);
    }

    @ParameterizedTest(name = "estado original={0}")
    @EnumSource(value = EstadoCita.class, names = {"ATENDIDA", "CANCELADA"})
    void modificar_citaNoProgramada_rechazaSinMutarNiConsultarOtrosDatos(
            EstadoCita estadoOriginal) {
        existente.setEstado(estadoOriginal);
        cambios.setEstado(EstadoCita.PROGRAMADA);
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.of(existente));

        IllegalStateException error = assertThrows(
                IllegalStateException.class, () -> servicio.modificar(ID_CITA, cambios));

        assertEquals("Solo se pueden modificar citas programadas.", error.getMessage());
        comprobarCitaOriginalSinCambios(estadoOriginal);
        verify(repositorio).findById(ID_CITA);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void modificar_horarioOcupado_rechazaSinMutarNiGuardarExistente() {
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.of(existente));
        when(repositorioMascotas.findById(7)).thenReturn(Optional.of(mascotaPersistida));
        when(repositorio.existsByFechaAndHoraAndEstadoNotAndIdNot(
                cambios.getFecha(), cambios.getHora(), EstadoCita.CANCELADA, ID_CITA))
                .thenReturn(true);

        IllegalStateException error = assertThrows(
                IllegalStateException.class, () -> servicio.modificar(ID_CITA, cambios));

        assertEquals("El nuevo horario solicitado ya está ocupado.", error.getMessage());
        comprobarCitaOriginalSinCambios();
        verify(repositorio).existsByFechaAndHoraAndEstadoNotAndIdNot(
                cambios.getFecha(), cambios.getHora(), EstadoCita.CANCELADA, ID_CITA);
        verify(repositorio, never()).saveAndFlush(any(Cita.class));
    }

    @Test
    void modificar_datosInvalidos_rechazaSinMutarNiGuardarExistente() {
        cambios.setMotivo("   ");
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.of(existente));

        assertThrows(IllegalArgumentException.class, () -> servicio.modificar(ID_CITA, cambios));

        comprobarCitaOriginalSinCambios();
        verify(repositorio).findById(ID_CITA);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void modificar_mascotaInexistente_rechazaSinMutarNiGuardarExistente() {
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.of(existente));
        when(repositorioMascotas.findById(7)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.modificar(ID_CITA, cambios));

        assertEquals("La mascota seleccionada no existe.", error.getMessage());
        comprobarCitaOriginalSinCambios();
        verify(repositorio).findById(ID_CITA);
        verifyNoMoreInteractions(repositorio);
    }

    @Test
    void modificar_citaInexistente_rechazaSinConsultarMascotasNiGuardar() {
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.modificar(ID_CITA, cambios));

        assertEquals("Id de cita inexistente", error.getMessage());
        verify(repositorio).findById(ID_CITA);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    private void comprobarCitaOriginalSinCambios() {
        comprobarCitaOriginalSinCambios(EstadoCita.PROGRAMADA);
    }

    @Test
    void modificar_colisionConcurrente_devuelveConflictoDeHorario() {
        prepararModificacionDisponible();
        var violacion = new ConstraintViolationException("Horario duplicado",
                new SQLException("Duplicate entry", "23000", 1062), Cita.RESTRICCION_HORARIO);
        var errorBD = new DataIntegrityViolationException("Horario duplicado", violacion);
        when(repositorio.saveAndFlush(existente)).thenThrow(errorBD);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> servicio.modificar(ID_CITA, cambios));

        assertEquals("El nuevo horario solicitado ya está ocupado.", error.getMessage());
        assertSame(errorBD, error.getCause());
    }

    @Test
    void modificar_otroErrorDeIntegridad_noLoPresentaComoHorarioOcupado() {
        prepararModificacionDisponible();
        var errorBD = new DataIntegrityViolationException("Otra restricción");
        when(repositorio.saveAndFlush(existente)).thenThrow(errorBD);

        assertSame(errorBD, assertThrows(DataIntegrityViolationException.class,
                () -> servicio.modificar(ID_CITA, cambios)));
    }

    private void comprobarCitaOriginalSinCambios(EstadoCita estadoEsperado) {
        assertAll(
                () -> assertEquals(ID_CITA, existente.getId()),
                () -> assertSame(mascotaOriginal, existente.getMascota()),
                () -> assertEquals(FECHA_ORIGINAL, existente.getFecha()),
                () -> assertEquals(HORA_ORIGINAL, existente.getHora()),
                () -> assertEquals("Control anterior", existente.getMotivo()),
                () -> assertEquals(estadoEsperado, existente.getEstado()));
    }

    private void prepararModificacionDisponible() {
        when(repositorio.findById(ID_CITA)).thenReturn(Optional.of(existente));
        when(repositorioMascotas.findById(7)).thenReturn(Optional.of(mascotaPersistida));
        when(repositorio.existsByFechaAndHoraAndEstadoNotAndIdNot(
                cambios.getFecha(), cambios.getHora(), EstadoCita.CANCELADA, ID_CITA))
                .thenReturn(false);
        when(repositorio.saveAndFlush(existente)).thenReturn(existente);
    }
}
